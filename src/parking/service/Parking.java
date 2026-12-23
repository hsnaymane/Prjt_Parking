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

/**
 * Logique métier du parking.
 *
 * <p><b>👤 Responsable : Nada</b> (étape 2).
 * <p><b>👤 Sophia</b> (étape 5) : rendre {@code entrer} / {@code sortir} thread-safe
 * (synchronized, puis ReentrantLock, wait/notifyAll quand le parking est plein).
 *
 * ⚠ Ne pas changer les signatures publiques : Nawal et Manar s'appuient dessus.
 */
public class Parking {

    private final String nom;
    private final List<Place> places = new ArrayList<>();
    private final List<Ticket> tickets = new ArrayList<>(); // historique (en cours + clôturés)

    public Parking(String nom) {
        this.nom = nom;
    }

    /** Crée {@code nombre} places du type donné (numérotées à la suite). */
    public void ajouterPlaces(TypeVehicule type, int nombre) {
        for (int i = 0; i < nombre; i++) {
            places.add(new Place(places.size() + 1, type));
        }
    }

    /**
     * Fait entrer un véhicule : trouve une place libre compatible, l'occupe,
     * crée et enregistre un ticket.
     *
     * @throws ParkingPleinException s'il n'y a aucune place libre pour ce type
     */
    public Ticket entrer(Vehicule vehicule) throws ParkingPleinException {
        if (vehicule == null) {
            throw new IllegalArgumentException("Véhicule obligatoire");
        }

        // Le véhicule ne doit pas être déjà garé
        boolean dejaPresent = tickets.stream()
                .anyMatch(t -> t.estEnCours() && t.getVehicule().equals(vehicule));
        if (dejaPresent) {
            throw new IllegalStateException("Véhicule déjà dans le parking");
        }

        // Première place libre du bon type
        Place place = places.stream()
                .filter(p -> p.peutAccueillir(vehicule))
                .findFirst()
                .orElse(null);
        if (place == null) {
            throw new ParkingPleinException(vehicule.getType());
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
        String immat = immatriculation.trim().toUpperCase();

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
        return montant;
    }

    /**
     * Calcule le prix d'un stationnement.
     * Toute heure entamée est due (minimum 1 heure).
     */
    public double calculerTarif(Duration duree, TypeVehicule type) {
        long heures = Math.max(1, (long) Math.ceil(duree.toMinutes() / 60.0));
        return heures * type.getTarifHoraire();
    }

    /** Affiche l'état de toutes les places dans la console. */
    public void afficherEtat() {
        System.out.println("=== " + nom + " ===");
        places.forEach(System.out::println);
    }

    // ---- Accesseurs en lecture seule (utilisés par les Streams) ----

    public String getNom() {
        return nom;
    }

    public List<Place> getPlaces() {
        return Collections.unmodifiableList(places);
    }

    public List<Ticket> getTickets() {
        return Collections.unmodifiableList(tickets);
    }
}