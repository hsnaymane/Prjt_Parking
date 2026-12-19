package parking.service;

import parking.exception.ParkingPleinException;
import parking.exception.VehiculeIntrouvableException;
import parking.model.Place;
import parking.model.Ticket;
import parking.model.TypeVehicule;
import parking.model.Vehicule;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Logique métier du parking.
 *
 * <p><b>👤 Responsable : Nada</b> (étape 2) : implémenter les méthodes marquées TODO.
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
        // TODO (Nada) : chercher une place qui peutAccueillir(vehicule),
        //  l'occuper, créer un Ticket, l'ajouter à la liste, le retourner.
        //  Si aucune place : throw new ParkingPleinException(vehicule.getType());
        throw new UnsupportedOperationException("À implémenter par Nada");
    }

    /**
     * Fait sortir un véhicule : libère sa place, clôture le ticket et retourne le montant payé.
     *
     * @throws VehiculeIntrouvableException si le véhicule n'a pas de ticket en cours
     */
    public double sortir(String immatriculation) throws VehiculeIntrouvableException {
        // TODO (Nada) : trouver le ticket en cours de ce véhicule, calculer le tarif,
        //  ticket.cloturer(LocalDateTime.now(), montant), libérer la place, retourner le montant.
        throw new UnsupportedOperationException("À implémenter par Nada");
    }

    /**
     * Calcule le prix d'un stationnement.
     * Règle proposée : toute heure entamée est due (minimum 1 heure).
     */
    public double calculerTarif(Duration duree, TypeVehicule type) {
        // TODO (Nada) : appliquer la règle de tarification
        throw new UnsupportedOperationException("À implémenter par Nada");
    }

    /** Affiche l'état de toutes les places dans la console. */
    public void afficherEtat() {
        System.out.println("=== " + nom + " ===");
        places.forEach(System.out::println);
    }

    // ---- Accesseurs en lecture seule (utilisés par les Streams de Nawal) ----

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
