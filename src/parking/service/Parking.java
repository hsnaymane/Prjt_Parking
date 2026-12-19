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
 * ⚠ Ne pas changer les signatures publiques : Manar et Nawal s'appuient dessus.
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
        // TODO (Nada) :
        //  1. Vérifier que vehicule != null (sinon IllegalArgumentException)
        //     et qu'il n'a pas déjà un ticket en cours dans le parking.
        //  2. Chercher la première place où place.peutAccueillir(vehicule) est true.
        //  3. Si aucune place libre : throw new ParkingPleinException(vehicule.getType());
        //  4. Occuper la place, créer un Ticket(vehicule, place), l'ajouter à tickets et le retourner.
        throw new UnsupportedOperationException("À implémenter par Nada");
    }

    /**
     * Fait sortir un véhicule : libère sa place, clôture le ticket et retourne le montant payé.
     *
     * @throws VehiculeIntrouvableException si le véhicule n'a pas de ticket en cours
     */
    public double sortir(String immatriculation) throws VehiculeIntrouvableException {
        // TODO (Nada) :
        //  1. Normaliser immatriculation (trim().toUpperCase()).
        //  2. Chercher le ticket en cours (ticket.estEnCours()) pour cette immatriculation.
        //     Si absent : throw new VehiculeIntrouvableException(immatriculation);
        //  3. LocalDateTime sortie = LocalDateTime.now();
        //     Calculer la durée entre ticket.getHeureEntree() et sortie, puis calculerTarif(...).
        //  4. ticket.cloturer(sortie, montant), ticket.getPlace().liberer(), retourner montant.
        throw new UnsupportedOperationException("À implémenter par Nada");
    }

    /**
     * Calcule le prix d'un stationnement.
     * Règle proposée : toute heure entamée est due (minimum 1 heure).
     */
    public double calculerTarif(Duration duree, TypeVehicule type) {
        // TODO (Nada) : toute heure entamée est due (minimum 1 heure) :
        //  long heures = Math.max(1, (long) Math.ceil(duree.toMinutes() / 60.0));
        //  return heures * type.getTarifHoraire();
        throw new UnsupportedOperationException("À implémenter par Nada");
    }

    /** Affiche l'état de toutes les places dans la console. */
    public void afficherEtat() {
        System.out.println("=== " + nom + " ===");
        places.forEach(System.out::println);
    }

    // ---- Accesseurs en lecture seule (utilisés par les Streams de Manar) ----
    // TODO (Sophia - étape 5) : retourner une copie défensive sous verrou pour éviter ConcurrentModificationException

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
