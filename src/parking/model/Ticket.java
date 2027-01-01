package parking.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

/** Ticket créé à l'entrée d'un véhicule et clôturé à sa sortie. */
public class Ticket {

    // AtomicInteger : génère des identifiants uniques sans risque de conflit entre threads
    private static final AtomicInteger COMPTEUR = new AtomicInteger(0);

    private final int id;
    private final Vehicule vehicule;
    private final Place place;
    private final LocalDateTime heureEntree;
    // volatile : visibilité immédiate pour les lectures par les Streams et l'interface
    private volatile LocalDateTime heureSortie; // null tant que le véhicule est dans le parking
    private volatile double montant;

    public Ticket(Vehicule vehicule, Place place) {
        this(vehicule, place, LocalDateTime.now());
    }

    /** Constructeur utile pour les tests (heure d'entrée choisie). */
    public Ticket(Vehicule vehicule, Place place, LocalDateTime heureEntree) {
        this.id = COMPTEUR.incrementAndGet();
        this.vehicule = vehicule;
        this.place = place;
        this.heureEntree = heureEntree;
    }

    /** Clôture le ticket avec l'heure de sortie et le montant payé. */
    public void cloturer(LocalDateTime heureSortie, double montant) {
        this.heureSortie = heureSortie;
        this.montant = montant;
    }

    public boolean estEnCours() {
        return heureSortie == null;
    }

    /** Durée de stationnement (jusqu'à maintenant si le ticket est en cours). */
    public Duration getDuree() {
        LocalDateTime fin = (heureSortie != null) ? heureSortie : LocalDateTime.now();
        return Duration.between(heureEntree, fin);
    }

    public int getId() { return id; }
    public Vehicule getVehicule() { return vehicule; }
    public Place getPlace() { return place; }
    public LocalDateTime getHeureEntree() { return heureEntree; }
    public LocalDateTime getHeureSortie() { return heureSortie; }
    public double getMontant() { return montant; }

    @Override
    public String toString() {
        return "Ticket#" + id + " " + vehicule + " place " + place.getNumero()
                + (estEnCours() ? " (en cours)" : " payé " + montant + " DH");
    }
}
