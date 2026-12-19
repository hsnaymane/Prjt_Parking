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
 * Statistiques du parking, calculées uniquement avec l'API Stream.
 *
 * <p><b>👤 Responsable : Nawal</b> (étape 3).
 * Données sources : {@code parking.getPlaces()} et {@code parking.getTickets()}.
 */
public class ParkingStatistiques {

    private final Parking parking;

    public ParkingStatistiques(Parking parking) {
        this.parking = parking;
    }

    /** Toutes les places libres. */
    public List<Place> placesLibres() {
        // TODO (Nawal) : stream().filter(Place::estLibre).collect(...)
        throw new UnsupportedOperationException("À implémenter par Nawal");
    }

    /** Nombre de places libres par type (groupingBy + counting). */
    public Map<TypeVehicule, Long> placesLibresParType() {
        // TODO (Nawal)
        throw new UnsupportedOperationException("À implémenter par Nawal");
    }

    /** Somme des montants des tickets clôturés. */
    public double recetteTotale() {
        // TODO (Nawal) : filter(!estEnCours).mapToDouble(Ticket::getMontant).sum()
        throw new UnsupportedOperationException("À implémenter par Nawal");
    }

    /** Recette par type de véhicule (groupingBy + summingDouble). */
    public Map<TypeVehicule, Double> recetteParType() {
        // TODO (Nawal)
        throw new UnsupportedOperationException("À implémenter par Nawal");
    }

    /** Véhicules actuellement garés d'un type donné. */
    public List<Vehicule> vehiculesParType(TypeVehicule type) {
        // TODO (Nawal) : tickets en cours -> map(Ticket::getVehicule) -> filter(type)
        throw new UnsupportedOperationException("À implémenter par Nawal");
    }

    /** Véhicules garés depuis plus longtemps que {@code duree}. */
    public List<Vehicule> vehiculesGaresDepuisPlusDe(Duration duree) {
        // TODO (Nawal)
        throw new UnsupportedOperationException("À implémenter par Nawal");
    }

    /** Ticket avec le stationnement le plus long (max + Comparator). */
    public Optional<Ticket> stationnementLePlusLong() {
        // TODO (Nawal)
        throw new UnsupportedOperationException("À implémenter par Nawal");
    }

    /** Pourcentage de places occupées (0 à 100). */
    public double tauxOccupation() {
        // TODO (Nawal)
        throw new UnsupportedOperationException("À implémenter par Nawal");
    }
}
