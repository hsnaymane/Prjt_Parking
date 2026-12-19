package parking.stats;

import parking.model.Place;
import parking.model.Ticket;
import parking.model.TypeVehicule;
import parking.model.Vehicule;
import parking.service.Parking;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Statistiques du parking, calculées uniquement avec l'API Stream (zéro boucle for/while).
 *
 * <p><b>👤 Responsable : Manar</b> (étape 3 — sur {@code main} après Nada).
 * Données sources : {@code parking.getPlaces()} et {@code parking.getTickets()}.
 */
public class ParkingStatistiques {

    private final Parking parking;

    public ParkingStatistiques(Parking parking) {
        this.parking = parking;
    }

    /** Toutes les places actuellement libres. */
    public List<Place> placesLibres() {
        // TODO (Manar) : parking.getPlaces().stream().filter(Place::estLibre).collect(Collectors.toList())
        throw new UnsupportedOperationException("À implémenter par Manar");
    }

    /** Nombre de places libres par type (Collectors.groupingBy + Collectors.counting). */
    public Map<TypeVehicule, Long> placesLibresParType() {
        // TODO (Manar) : filtrer Place::estLibre puis groupingBy(Place::getType, counting())
        throw new UnsupportedOperationException("À implémenter par Manar");
    }

    /** Somme des montants des tickets clôturés. */
    public double recetteTotale() {
        // TODO (Manar) : filtrer t -> !t.estEnCours() puis mapToDouble(Ticket::getMontant).sum()
        throw new UnsupportedOperationException("À implémenter par Manar");
    }

    /** Recette par type de véhicule (Collectors.groupingBy + Collectors.summingDouble). */
    public Map<TypeVehicule, Double> recetteParType() {
        // TODO (Manar) : sur les tickets clôturés, groupingBy(t -> t.getVehicule().getType(), summingDouble(Ticket::getMontant))
        throw new UnsupportedOperationException("À implémenter par Manar");
    }

    /** Véhicules actuellement garés d'un type donné. */
    public List<Vehicule> vehiculesParType(TypeVehicule type) {
        // TODO (Manar) : tickets en cours (Ticket::estEnCours) -> map(Ticket::getVehicule) -> filter(v -> v.getType() == type)
        throw new UnsupportedOperationException("À implémenter par Manar");
    }

    /** Véhicules actuellement garés depuis plus longtemps que {@code duree}. */
    public List<Vehicule> vehiculesGaresDepuisPlusDe(Duration duree) {
        // TODO (Manar) : tickets en cours -> filter(t -> t.getDuree().compareTo(duree) > 0) -> map(Ticket::getVehicule)
        throw new UnsupportedOperationException("À implémenter par Manar");
    }

    /** Ticket ayant la plus longue durée de stationnement (max + Comparator.comparing). */
    public Optional<Ticket> stationnementLePlusLong() {
        // TODO (Manar) : parking.getTickets().stream().max(Comparator.comparing(Ticket::getDuree))
        throw new UnsupportedOperationException("À implémenter par Manar");
    }

    /** Pourcentage de places occupées (0.0 à 100.0 ; retourne 0.0 si aucune place). */
    public double tauxOccupation() {
        // TODO (Manar) : compter les places non libres via stream().filter(p -> !p.estLibre()).count()
        throw new UnsupportedOperationException("À implémenter par Manar");
    }
}
