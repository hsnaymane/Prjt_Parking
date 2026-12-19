package parking.concurrent;

import parking.model.Vehicule;
import parking.service.Parking;

import java.util.List;

/**
 * Lance plusieurs véhicules en parallèle sur le même parking.
 *
 * <p><b>👤 Responsable : Manar</b> (étape 4).
 * Objectif bonus : montrer qu'AVANT la synchronisation de Sophia,
 * deux véhicules peuvent obtenir la même place (race condition).
 */
public class SimulationParking {

    private final Parking parking;

    public SimulationParking(Parking parking) {
        this.parking = parking;
    }

    /**
     * Exécute une VehiculeTask par véhicule avec un pool de threads
     * et attend la fin de toutes les tâches.
     */
    public void lancer(List<Vehicule> vehicules, int nombreThreads) throws InterruptedException {
        // TODO (Manar) :
        //  ExecutorService pool = Executors.newFixedThreadPool(nombreThreads);
        //  soumettre une VehiculeTask par véhicule,
        //  pool.shutdown(); pool.awaitTermination(...);
        throw new UnsupportedOperationException("À implémenter par Manar");
    }
}
