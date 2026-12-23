package parking.concurrent;

import parking.model.Vehicule;
import parking.service.Parking;

import java.util.List;

/**
 * Lance plusieurs véhicules en parallèle sur le même parking.
 *
 * <p><b>👤 Responsable : Nawal</b> (étape 4 — sur {@code main} après Nada).
 * Objectif bonus : montrer qu'AVANT la synchronisation de Sophia,
 * deux véhicules lancés en même temps peuvent obtenir la même place (race condition).
 */
public class SimulationParking {

    private final Parking parking;

    public SimulationParking(Parking parking) {
        this.parking = parking;
    }

    /**
     * Exécute une {@link VehiculeTask} par véhicule avec un pool de threads
     * et attend la fin de toutes les tâches.
     */
    public void lancer(List<Vehicule> vehicules, int nombreThreads) throws InterruptedException {
        // TODO (Nawal) :
        //  1. Créer ExecutorService pool = Executors.newFixedThreadPool(nombreThreads);
        //  2. Pour chaque véhicule, soumettre new VehiculeTask(parking, v) au pool.
        //  3. Appeler pool.shutdown() puis pool.awaitTermination(1, TimeUnit.MINUTES).
        //  Bonus conseillé : ajouter une méthode genererFlotte(int n) et/ou une variante Callable<Double>.
        throw new UnsupportedOperationException("À implémenter par Nawal");
    }
}
