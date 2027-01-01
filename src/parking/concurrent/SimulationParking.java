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

/** Lance plusieurs véhicules en parallèle avec un pool de threads. */
public class SimulationParking {

    private final Parking parking;

    public SimulationParking(Parking parking) {
        this.parking = parking;
    }

    /** Exécute une VehiculeTask par véhicule avec un pool fixe et attend la fin. */
    public void lancer(List<Vehicule> vehicules, int nombreThreads) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(nombreThreads);
        try {
            for (Vehicule v : vehicules) {
                pool.execute(new VehiculeTask(parking, v));
            }
        } finally {
            // Garantie d'arrêt propre du pool même en cas d'erreur
            fermer(pool);
        }
        System.out.println("Fin de la simulation");
    }

    /** Lance les véhicules en parallèle avec Callable/Future et retourne la recette totale. */
    public double lancerAvecRecette(List<Vehicule> vehicules, int nombreThreads) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(nombreThreads);
        List<Future<Double>> resultats = new ArrayList<>();
        try {
            // Soumission des tâches : chaque Future représente un paiement futur
            for (Vehicule v : vehicules) {
                VehiculeTask task = new VehiculeTask(parking, v);
                Callable<Double> callable = () -> task.stationner();
                resultats.add(pool.submit(callable));
            }

            // Attente des résultats et cumul des recettes
            double total = 0;
            for (Future<Double> resultat : resultats) {
                try {
                    total += resultat.get(); // bloquant jusqu'à la sortie du véhicule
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
    
    /** Refuse les nouvelles tâches puis attend proprement la fin de celles en cours. */
    private void fermer(ExecutorService pool) throws InterruptedException {
        pool.shutdown();
        if (!pool.awaitTermination(1, TimeUnit.MINUTES)) {
            System.out.println("Délai dépassé : arrêt forcé du pool");
            pool.shutdownNow();
        }
    }
}
