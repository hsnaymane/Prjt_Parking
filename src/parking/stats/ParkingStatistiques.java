package parking.stats;

import parking.model.Place;
import parking.model.Ticket;
import parking.model.TypeVehicule;
import parking.model.Vehicule;
import parking.service.Parking;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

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
        return parking.getPlaces().stream()
                .filter(p -> p.estLibre())
                .collect(Collectors.toList());
    }

    /** Nombre de places libres par type (Collectors.groupingBy + Collectors.counting). */
    public Map<TypeVehicule, Long> placesLibresParType() {
        return parking.getPlaces().stream()
                .filter(p -> p.estLibre())
                .collect(Collectors.groupingBy(
                        Place::getType,
                        Collectors.counting()
                ));
    }

    /** Somme des montants des tickets clôturés. */
    public double recetteTotale() {
        return parking.getTickets().stream()
                .filter(t -> !t.estEnCours())
                .mapToDouble(t -> t.getMontant())
                .sum();
    }

    /** Recette par type de véhicule (Collectors.groupingBy + Collectors.summingDouble). */
    public Map<TypeVehicule, Double> recetteParType() {
        return parking.getTickets().stream()
                .filter(t -> !t.estEnCours())
                .collect(Collectors.groupingBy(
                        t -> t.getVehicule().getType(),
                        Collectors.summingDouble(Ticket::getMontant)
                ));
    }

    /** Véhicules actuellement garés d'un type donné. */
    public List<Vehicule> vehiculesParType(TypeVehicule type) {
        return parking.getTickets().stream()
                .filter(t -> t.estEnCours())
                .map(t -> t.getVehicule())
                .filter(v -> v.getType() == type)
                .collect(Collectors.toList());
    }

    /** Véhicules actuellement garés depuis plus longtemps que {@code duree}. */
    public List<Vehicule> vehiculesGaresDepuisPlusDe(Duration duree) {
        return parking.getTickets().stream()
                .filter(t -> t.estEnCours())
                .filter(t -> t.getDuree().compareTo(duree) > 0)
                .map(t -> t.getVehicule())
                .collect(Collectors.toList());
    }

    /** Ticket ayant la plus longue durée de stationnement (max + Comparator.comparing). */
    public Optional<Ticket> stationnementLePlusLong() {
        return parking.getTickets().stream()
                .max(Comparator.comparing(t -> t.getDuree()));
    }

    /** Pourcentage de places occupées (0.0 à 100.0 ; retourne 0.0 si aucune place). */
    public double tauxOccupation() {
        List<Place> places = parking.getPlaces();
        int total = places.size();
        if (total == 0) {
            return 0.0;
        }
        long occupees = places.stream()
                .filter(p -> !p.estLibre())
                .count();
        return (occupees * 100.0) / total;
    }

    /** Affiche toutes les statistiques dans la console. */
    public void afficherStatistiques() {
        System.out.println("===== Statistiques =====");
        System.out.println("Places libres : " + placesLibres().size());

        placesLibresParType().forEach((type, nb) -> {
            System.out.println("  " + type + " : " + nb);
        });

        System.out.println(String.format("Taux d'occupation : %.1f %%", tauxOccupation()));
        System.out.println("Recette totale : " + recetteTotale() + " DH");

        recetteParType().forEach((type, montant) -> {
            System.out.println("  " + type + " : " + montant + " DH");
        });

        stationnementLePlusLong().ifPresent(t ->
                System.out.println("Stationnement le plus long : " + t));
    }
}