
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

/** Classe qui permet de calculer les statistiques du parking avec l'API Stream. */
public class ParkingStatistiques {

    private final Parking parking;

    public ParkingStatistiques(Parking parking) {
        this.parking = parking;
    }

    // Retourne la liste de toutes les places libres
    public List<Place> placesLibres() {
        return parking.getPlaces().stream()
                .filter(p -> p.estLibre())
                .collect(Collectors.toList());
    }

    // Compte les places libres pour chaque type de véhicule
    public Map<TypeVehicule, Long> placesLibresParType() {
        return parking.getPlaces().stream()
                .filter(p -> p.estLibre())
                .collect(Collectors.groupingBy(
                        Place::getType,
                        Collectors.counting()
                ));
    }

    // Calcule la recette totale des tickets clôturés
    public double recetteTotale() {
        return parking.getTickets().stream()
                .filter(t -> !t.estEnCours())
                .mapToDouble(t -> t.getMontant())
                .sum();
    }

    // Calcule la recette totale pour chaque type de véhicule
    public Map<TypeVehicule, Double> recetteParType() {
        return parking.getTickets().stream()
                .filter(t -> !t.estEnCours())
                .collect(Collectors.groupingBy(
                        t -> t.getVehicule().getType(),
                        Collectors.summingDouble(Ticket::getMontant)
                ));
    }

    // Retourne les véhicules actuellement garés selon leur type
    public List<Vehicule> vehiculesParType(TypeVehicule type) {
        return parking.getTickets().stream()
                .filter(t -> t.estEnCours())
                .map(t -> t.getVehicule())
                .filter(v -> v.getType() == type)
                .collect(Collectors.toList());
    }

    // Retourne les véhicules garés depuis plus longtemps que la durée indiquée
    public List<Vehicule> vehiculesGaresDepuisPlusDe(Duration duree) {
        return parking.getTickets().stream()
                .filter(t -> t.estEnCours())
                .filter(t -> t.getDuree().compareTo(duree) > 0)
                .map(t -> t.getVehicule())
                .collect(Collectors.toList());
    }

    // Recherche le ticket ayant la plus longue durée de stationnement
    public Optional<Ticket> stationnementLePlusLong() {
        return parking.getTickets().stream()
                .max(Comparator.comparing(t -> t.getDuree()));
    }

    // Calcule le pourcentage de places occupées
    public double tauxOccupation() {
        List<Place> places = parking.getPlaces();
        int total = places.size();

        // Si le parking ne contient aucune place, on retourne 0
        if (total == 0) {
            return 0.0;
        }

        // On compte le nombre de places occupées
        long occupees = places.stream()
                .filter(p -> !p.estLibre())
                .count();

        return (occupees * 100.0) / total;
    }

    // Affiche les différentes statistiques du parking dans la console
    public void afficherStatistiques() {
        System.out.println("===== Statistiques =====");
        System.out.println("Places libres : " + placesLibres().size());

        // Affiche le nombre de places libres pour chaque type
        placesLibresParType().forEach((type, nb) -> {
            System.out.println("  " + type + " : " + nb);
        });

        System.out.println(String.format("Taux d'occupation : %.1f %%", tauxOccupation()));
        System.out.println("Recette totale : " + recetteTotale() + " DH");

        // Affiche la recette pour chaque type de véhicule
        recetteParType().forEach((type, montant) -> {
            System.out.println("  " + type + " : " + montant + " DH");
        });

        // Affiche le ticket ayant la plus longue durée de stationnement, s'il existe
        stationnementLePlusLong().ifPresent(t ->
                System.out.println("Stationnement le plus long : " + t));
    }
}
