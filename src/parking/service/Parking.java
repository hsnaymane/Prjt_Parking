package parking.service;

import parking.exception.ParkingPleinException;
import parking.exception.VehiculeIntrouvableException;
import parking.model.Place;
import parking.model.Ticket;
import parking.model.TypeVehicule;
import parking.model.Vehicule;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Logique métier du parking.
 *
 * <p><b>👤 Responsable : Nada</b> (étape 2).
 * <p><b>👤 Sophia</b> (étape 5) : {@code entrer} / {@code sortir} sont thread-safe
 * grâce à un ReentrantLock, et une Condition fait patienter les véhicules quand c'est plein.
 *
 * ⚠ Ne pas changer les signatures publiques : Manar et Nawal s'appuient dessus.
 */
public class Parking {

    private final String nom;
    private final List<Place> places = new ArrayList<>();
    private final List<Ticket> tickets = new ArrayList<>(); // historique (en cours + clôturés)

    // Un seul thread à la fois peut lire ou modifier les places et les tickets.
    // true = verrou équitable : le thread qui attend depuis le plus longtemps passe d'abord.
    private final ReentrantLock verrou = new ReentrantLock(true);

    // "Salle d'attente" des véhicules quand il n'y a pas de place compatible.
    private final Condition placeLiberee = verrou.newCondition();

    public Parking(String nom) {
        this.nom = nom;
    }

    /** Crée {@code nombre} places du type donné (numérotées à la suite). */
    public void ajouterPlaces(TypeVehicule type, int nombre) {
        verrou.lock();
        try {
            for (int i = 0; i < nombre; i++) {
                places.add(new Place(places.size() + 1, type));
            }
            placeLiberee.signalAll(); // de nouvelles places sont disponibles
        } finally {
            verrou.unlock();
        }
    }

    /**
     * Fait entrer un véhicule : trouve une place libre compatible, l'occupe,
     * crée et enregistre un ticket.
     *
     * @throws ParkingPleinException s'il n'y a aucune place libre pour ce type
     */
    public Ticket entrer(Vehicule vehicule) throws ParkingPleinException {
        verrou.lock();
        try {
            verifierVehicule(vehicule);
            Place place = chercherPlace(vehicule);
            if (place == null) {
                throw new ParkingPleinException(vehicule.getType());
            }
            return garer(vehicule, place);
        } finally {
            verrou.unlock(); // toujours exécuté, même en cas d'exception
        }
    }

    /**
     * Comme {@link #entrer}, mais si aucune place compatible n'est libre, le véhicule
     * patiente à la barrière jusqu'à ce qu'une place se libère.
     *
     * @param timeoutMs attente maximale en millisecondes
     * @throws ParkingPleinException si le délai est dépassé
     * @throws InterruptedException  si le thread est interrompu pendant l'attente
     */
    public Ticket entrerAvecAttente(Vehicule vehicule, long timeoutMs)
            throws ParkingPleinException, InterruptedException {
        long tempsRestant = TimeUnit.MILLISECONDS.toNanos(timeoutMs);

        verrou.lockInterruptibly();
        try {
            verifierVehicule(vehicule);
            Place place = chercherPlace(vehicule);
            if (place == null) {
                System.out.println("[" + Thread.currentThread().getName() + "] "
                        + vehicule + " patiente à la barrière...");
            }

            // while et pas if : au réveil, un autre véhicule a pu prendre la place
            while (place == null) {
                if (tempsRestant <= 0) {
                    throw new ParkingPleinException(vehicule.getType());
                }
                // awaitNanos rend le verrou pendant l'attente, puis le reprend au réveil
                tempsRestant = placeLiberee.awaitNanos(tempsRestant);
                verifierVehicule(vehicule);
                place = chercherPlace(vehicule);
            }
            return garer(vehicule, place);
        } finally {
            verrou.unlock();
        }
    }

    // ---- Méthodes internes : à appeler uniquement quand on a le verrou ----

    /** Le véhicule doit exister et ne pas être déjà garé. */
    private void verifierVehicule(Vehicule vehicule) {
        if (vehicule == null) {
            throw new IllegalArgumentException("Véhicule obligatoire");
        }
        boolean dejaPresent = tickets.stream()
                .anyMatch(t -> t.estEnCours() && t.getVehicule().equals(vehicule));
        if (dejaPresent) {
            throw new IllegalStateException("Véhicule déjà dans le parking");
        }
    }

    /** Première place libre du bon type, ou null s'il n'y en a pas. */
    private Place chercherPlace(Vehicule vehicule) {
        return places.stream()
                .filter(p -> p.peutAccueillir(vehicule))
                .findFirst()
                .orElse(null);
    }

    /** Occupe la place et crée le ticket. */
    private Ticket garer(Vehicule vehicule, Place place) {
        // Sécurité anti-collision : ne doit jamais arriver grâce au verrou
        if (!place.estLibre()) {
            throw new IllegalStateException("Place " + place.getNumero() + " déjà occupée");
        }
        place.occuper(vehicule);
        Ticket ticket = new Ticket(vehicule, place);
        tickets.add(ticket);
        return ticket;
    }

    /**
     * Fait sortir un véhicule : libère sa place, clôture le ticket et retourne le montant payé.
     *
     * @throws VehiculeIntrouvableException si le véhicule n'a pas de ticket en cours
     */
    public double sortir(String immatriculation) throws VehiculeIntrouvableException {
        if (immatriculation == null || immatriculation.trim().isEmpty()) {
            throw new IllegalArgumentException("Immatriculation obligatoire");
        }
        String immat = immatriculation.trim().toUpperCase();

        verrou.lock();
        try {
            Ticket ticket = tickets.stream()
                    .filter(t -> t.estEnCours() && t.getVehicule().getImmatriculation().equals(immat))
                    .findFirst()
                    .orElse(null);
            if (ticket == null) {
                throw new VehiculeIntrouvableException(immatriculation);
            }

            LocalDateTime heureSortie = LocalDateTime.now();
            Duration duree = Duration.between(ticket.getHeureEntree(), heureSortie);
            double montant = calculerTarif(duree, ticket.getVehicule().getType());

            ticket.cloturer(heureSortie, montant);
            ticket.getPlace().liberer();
            placeLiberee.signalAll(); // réveille les véhicules qui attendent
            return montant;
        } finally {
            verrou.unlock();
        }
    }

    /**
     * Calcule le prix d'un stationnement.
     * Toute heure entamée est due (minimum 1 heure).
     */
    public double calculerTarif(Duration duree, TypeVehicule type) {
        long heures = Math.max(1, (long) Math.ceil(duree.toSeconds() / 3600.0));
        return heures * type.getTarifHoraire();
    }

    /** Affiche l'état de toutes les places dans la console. */
    public void afficherEtat() {
        verrou.lock();
        try {
            System.out.println("=== " + nom + " ===");
            places.forEach(System.out::println);
        } finally {
            verrou.unlock();
        }
    }

    // ---- Accesseurs en lecture seule (utilisés par les Streams) ----
    // On renvoie une copie : les Streams peuvent la parcourir pendant la simulation.

    public String getNom() {
        return nom;
    }

    public List<Place> getPlaces() {
        verrou.lock();
        try {
            return Collections.unmodifiableList(new ArrayList<>(places));
        } finally {
            verrou.unlock();
        }
    }

    public List<Ticket> getTickets() {
        verrou.lock();
        try {
            return Collections.unmodifiableList(new ArrayList<>(tickets));
        } finally {
            verrou.unlock();
        }
    }
}