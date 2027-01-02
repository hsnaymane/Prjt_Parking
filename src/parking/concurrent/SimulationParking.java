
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
 * Classe qui permet de simuler plusieurs véhicules en même temps.
 */
public class SimulationParking {

    private final Parking parking;

    public SimulationParking(Parking parking) {
        this.parking = parking;
    }

    // Lance les véhicules en parallèle avec un nombre défini de threads
    public void lancer(List<Vehicule> vehicules, int nombreThreads) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(nombreThreads);

        try {
            // On crée et on lance une tâche pour chaque véhicule
            for (Vehicule v : vehicules) {
                pool.execute(new VehiculeTask(parking, v));
            }
        } finally {
            // On arrête le pool proprement après l'exécution des tâches
            fermer(pool);
        }

        System.out.println("Fin de la simulation");
    }

    // Lance les véhicules en parallèle et calcule la recette totale
    public double lancerAvecRecette(List<Vehicule> vehicules, int nombreThreads) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(nombreThreads);
        List<Future<Double>> resultats = new ArrayList<>();

        try {
            // On prépare et on lance une tâche pour chaque véhicule
            for (Vehicule v : vehicules) {
                VehiculeTask task = new VehiculeTask(parking, v);
                Callable<Double> callable = () -> task.stationner();
                resultats.add(pool.submit(callable));
            }

            // On attend les résultats et on additionne les recettes
            double total = 0;
            for (Future<Double> resultat : resultats) {
                try {
                    // On récupère le montant payé par chaque véhicule
                    total += resultat.get();
                } catch (ExecutionException e) {
                    // On affiche un message si un véhicule n'a pas pu être stationné
                    System.out.println("Véhicule non servi : " + e.getCause());
                }
            }
            return total;
        } finally {
            fermer(pool);
        }
    }

    // Génère une liste de véhicules avec des immatriculations différentes
    public List<Vehicule> genererFlotte(int nombre) {
        List<Vehicule> flotte = new ArrayList<>();

        for (int i = 1; i <= nombre; i++) {
            String immatriculation = (10000 + i) + "-A-6";

            // On crée un type de véhicule différent selon la valeur de i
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

    // Arrête le pool de threads proprement
    private void fermer(ExecutorService pool) throws InterruptedException {
        pool.shutdown();

        // On attend la fin des tâches pendant une minute maximum
        if (!pool.awaitTermination(1, TimeUnit.MINUTES)) {
            System.out.println("Délai dépassé : arrêt forcé du pool");
            pool.shutdownNow();
        }
    }
}
