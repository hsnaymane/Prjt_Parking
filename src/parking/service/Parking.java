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
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/** Logique du parking : places, tickets, tarification et synchronisation multi-threads. */
public class Parking {

    // === 1. Attributs et outils de synchronisation ===

    private final String nom;
    private final List<Place> places = new ArrayList<>();
    private final List<Ticket> tickets = new ArrayList<>(); // historique (en cours + clôturés)

    // Un seul thread à la fois peut lire ou modifier les places et les tickets.
    // true = verrou équitable (FIFO) : le thread qui attend le plus longtemps passe d'abord.
    private final ReentrantLock verrou = new ReentrantLock(true);

    // File d'attente logique des véhicules lorsqu'aucune place compatible n'est libre.
    private final Condition placeLiberee = verrou.newCondition();

    public Parking(String nom) {
        this.nom = nom;
    }

    /** Crée un nombre donné de places du type choisi, numérotées à la suite. */
    public void ajouterPlaces(TypeVehicule type, int nombre) {
        verrou.lock();
        try {
            for (int i = 0; i < nombre; i++) {
                places.add(new Place(places.size() + 1, type));
            }
            // Réveille les véhicules en attente car de nouvelles places viennent d'être créées
            placeLiberee.signalAll();
        } finally {
            verrou.unlock();
        }
    }

    // === 2. Entrée individuelle (immédiate ou avec attente) ===

    /** Fait entrer un véhicule immédiatement ou lève ParkingPleinException si c'est plein. */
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

    /** Fait entrer un véhicule en attendant qu'une place se libère (jusqu'à timeoutMs). */
    public Ticket entrerAvecAttente(Vehicule vehicule, long timeoutMs)
            throws ParkingPleinException, InterruptedException {
        long tempsRestant = TimeUnit.MILLISECONDS.toNanos(timeoutMs);

        // lockInterruptibly permet d'interrompre proprement un thread qui attend le verrou
        verrou.lockInterruptibly();
        try {
            verifierVehicule(vehicule);
            Place place = chercherPlace(vehicule);
            if (place == null) {
                System.out.println("[" + Thread.currentThread().getName() + "] "
                        + vehicule + " patiente à la barrière...");
            }

            // Boucle while (et jamais if) : au réveil, un autre véhicule a pu prendre la place
            while (place == null) {
                if (tempsRestant <= 0) {
                    throw new ParkingPleinException(vehicule.getType());
                }
                // awaitNanos libère temporairement le verrou, dort, puis reprend le verrou au réveil
                tempsRestant = placeLiberee.awaitNanos(tempsRestant);
                verifierVehicule(vehicule);
                place = chercherPlace(vehicule);
            }
            return garer(vehicule, place);
        } finally {
            verrou.unlock();
        }
    }

    // === 3. Réservation de groupe sans interblocage (tryLock) ===

    /** Réserve un groupe de places sans deadlock avec tryLock (délai par défaut : 30 s). */
    public List<Ticket> entrerGroupeAvecTryLock(String nomGroupe, List<Vehicule> groupe)
            throws ParkingPleinException, InterruptedException {
        return entrerGroupeAvecTryLock(nomGroupe, groupe, 30_000);
    }

    /** Réserve toutes les places d'un groupe avec tryLock ; relâche tout et réessaie si une manque. */
    public List<Ticket> entrerGroupeAvecTryLock(String nomGroupe, List<Vehicule> groupe, long timeoutMs)
            throws ParkingPleinException, InterruptedException {
        validerListeGroupe(groupe);

        verrou.lock();
        try {
            verifierCapaciteTotalePourGroupe(groupe);
        } finally {
            verrou.unlock();
        }

        long limite = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeoutMs);
        int tentatives = 0;
        boolean reussi = false;
        List<Ticket> ticketsGroupe = new ArrayList<>(groupe.size());

        while (!reussi) {
            if (System.nanoTime() >= limite) {
                throw new ParkingPleinException(groupe.get(0).getType());
            }
            tentatives++;
            List<Place> prises = new ArrayList<>(groupe.size());

            try {
                // 1. On essaie de prendre les verrous des places une par une avec tryLock()
                List<Place> instantane = getPlaces();
                for (Vehicule v : groupe) {
                    Place candidate = null;
                    for (Place p : instantane) {
                        if (!prises.contains(p) && p.peutAccueillir(v)) {
                            if (p.getVerrouPlace().tryLock()) {
                                if (p.peutAccueillir(v)) {
                                    candidate = p;
                                    prises.add(p);
                                    break;
                                } else {
                                    p.getVerrouPlace().unlock();
                                }
                            }
                        }
                    }
                    if (candidate == null) {
                        break; // une place manque : on s'arrête et on relâche tout dans finally
                    }
                }

                // 2. Si toutes les places du groupe sont obtenues : attribution atomique
                if (prises.size() == groupe.size()) {
                    verrou.lock();
                    try {
                        for (Vehicule v : groupe) {
                            verifierVehicule(v);
                        }
                        if (prises.stream().allMatch(Place::estLibre)) {
                            for (int i = 0; i < groupe.size(); i++) {
                                ticketsGroupe.add(garer(groupe.get(i), prises.get(i)));
                            }
                            reussi = true;
                        }
                    } finally {
                        verrou.unlock();
                    }
                }
            } finally {
                // 3. Relâcher systématiquement tous les verrous acquis (évite toute fuite de verrou)
                for (Place p : prises) {
                    if (p.getVerrouPlace().isHeldByCurrentThread()) {
                        p.getVerrouPlace().unlock();
                    }
                }
            }

            // 4. Si échec : pause aléatoire (évite le livelock) avant de réessayer
            if (!reussi) {
                Thread.sleep(ThreadLocalRandom.current().nextInt(100, 300));
            }
        }

        System.out.println("[" + nomGroupe + "] a obtenu ses " + groupe.size()
                + " places après " + tentatives + " tentative(s) tryLock.");
        return ticketsGroupe;
    }

    // === 4. Sortie, facturation et réveil des threads ===

    /** Fait sortir tous les véhicules d'un groupe et retourne le montant total payé. */
    public double sortirGroupe(List<Vehicule> groupe) throws VehiculeIntrouvableException {
        if (groupe == null || groupe.isEmpty()) {
            throw new IllegalArgumentException("Groupe vide");
        }
        verrou.lock();
        try {
            List<Ticket> ticketsASortir = new ArrayList<>(groupe.size());
            for (Vehicule v : groupe) {
                String immat = v.getImmatriculation();
                Ticket ticket = tickets.stream()
                        .filter(t -> t.estEnCours() && t.getVehicule().getImmatriculation().equals(immat))
                        .findFirst()
                        .orElse(null);
                if (ticket == null) {
                    throw new VehiculeIntrouvableException(immat);
                }
                ticketsASortir.add(ticket);
            }

            LocalDateTime heureSortie = LocalDateTime.now();
            double total = 0.0;
            for (Ticket ticket : ticketsASortir) {
                Duration duree = Duration.between(ticket.getHeureEntree(), heureSortie);
                double montant = calculerTarif(duree, ticket.getVehicule().getType());
                ticket.cloturer(heureSortie, montant);
                ticket.getPlace().liberer();
                total += montant;
            }
            placeLiberee.signalAll();
            return total;
        } finally {
            verrou.unlock();
        }
    }

    // ---- Méthodes internes : à appeler uniquement quand on a le verrou ----

    private void validerListeGroupe(List<Vehicule> groupe) {
        if (groupe == null || groupe.isEmpty()) {
            throw new IllegalArgumentException("Le groupe doit contenir au moins un véhicule");
        }
        Set<Vehicule> uniques = new HashSet<>();
        for (Vehicule v : groupe) {
            if (v == null) {
                throw new IllegalArgumentException("Véhicule null dans le groupe");
            }
            if (!uniques.add(v)) {
                throw new IllegalArgumentException("Immatriculation en double dans le groupe : " + v);
            }
        }
    }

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

    /** Vérifie que le parking possède au total assez de places de chaque type pour ce groupe. */
    private void verifierCapaciteTotalePourGroupe(List<Vehicule> groupe) throws ParkingPleinException {
        for (TypeVehicule type : TypeVehicule.values()) {
            long demandes = groupe.stream().filter(v -> v.getType() == type).count();
            if (demandes > 0) {
                long capaciteType = places.stream().filter(p -> p.getType() == type).count();
                if (demandes > capaciteType) {
                    throw new ParkingPleinException(type);
                }
            }
        }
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

    /** Fait sortir un véhicule, libère sa place, clôture son ticket et retourne le montant. */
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

    /** Calcule le tarif : toute heure entamée est due (minimum 1 heure). */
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

    // === 5. Accesseurs thread-safe (copies défensives) ===
    // Renvoie une copie prise sous verrou : les Streams peuvent parcourir la liste
    // pendant une simulation sans risquer de ConcurrentModificationException.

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