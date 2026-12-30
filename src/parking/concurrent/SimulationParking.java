package parking.concurrent;

import parking.model.Camion;
import parking.model.Moto;
import parking.model.Vehicule;
import parking.model.Voiture;
import parking.service.Parking;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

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
        ExecutorService pool = Executors.newFixedThreadPool(nombreThreads);
        try {
            for (Vehicule v : vehicules) {
                pool.execute(new VehiculeTask(parking, v));
            }
        } finally {
            fermer(pool);
        }
        System.out.println("Fin de la simulation");
    }
    
    /** lance les véhicules et renvoie le total des montants payés */
    public double lancerAvecRecette(List<Vehicule> vehicules, int nombreThreads) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(nombreThreads);
        List<Future<Double>> resultats = new ArrayList<>();
        try {
            for (Vehicule v : vehicules) {
                VehiculeTask task = new VehiculeTask(parking, v);
                Callable<Double> callable = () -> task.stationner();
                resultats.add(pool.submit(callable));
            }

            double total = 0;
            for (Future<Double> resultat : resultats) {
                try {
                    total += resultat.get(); // attend la fin de la tâche
                } catch (ExecutionException e) {
                    System.out.println("Véhicule non servi : " + e.getCause());
                }
            }
            return total;
        } finally {
            fermer(pool);
        }
    }
    
    /** Crée un mélange de voitures, motos et camions avec des immatriculations uniques. */
    public List<Vehicule> genererFlotte(int nombre) {
        List<Vehicule> flotte = new ArrayList<>();
        for (int i = 1; i <= nombre; i++) {
            String immatriculation = (10000 + i) + "-A-6";
            if (i % 3 == 0) {
                flotte.add(new Camion(immatriculation));
            } else if (i % 3 == 1) {
                flotte.add(new Voiture(immatriculation));
            } else {
                flotte.add(new Moto(immatriculation));
            }
        }
        return flotte;
    }
    
    /** Refuse les nouvelles tâches puis attend la fin de celles déjà soumises. */
    private void fermer(ExecutorService pool) throws InterruptedException {
        pool.shutdown();
        if (!pool.awaitTermination(1, TimeUnit.MINUTES)) {
            System.out.println("Délai dépassé : arrêt forcé du pool");
            pool.shutdownNow();
        }
    }
}
