package parking.concurrent;

import parking.exception.ParkingException;
import parking.model.Ticket;
import parking.model.Vehicule;
import parking.service.Parking;

import java.util.concurrent.ThreadLocalRandom;
/** Tâche exécutée par un thread : un véhicule entre, attend un peu, puis sort. */
public class VehiculeTask implements Runnable {

    /** Attente maximale à la barrière quand le parking est plein (en ms). */
    private static final long ATTENTE_MAX_MS = 30_000;

    private final Parking parking;
    private final Vehicule vehicule;

    public VehiculeTask(Parking parking, Vehicule vehicule) {
        this.parking = parking;
        this.vehicule = vehicule;
    }

    @Override
    public void run() {
        String nomThread = Thread.currentThread().getName();
        try {
            stationner();
        } catch (ParkingException e) {
            System.out.println("[" + nomThread + "] " + vehicule + " refusé : " + e.getMessage());
        } catch (InterruptedException e) {
            // Bonne pratique Java : restaurer l'indicateur d'interruption du thread
            Thread.currentThread().interrupt();
            System.out.println("[" + nomThread + "] " + vehicule + " interrompu");
        }
    }

    /** Cycle complet : entrée (avec attente si plein), pause aléatoire, puis sortie. */
    double stationner() throws ParkingException, InterruptedException {
        String nomThread = Thread.currentThread().getName();

        // 1. Entrée sécurisée dans le parking (patiente si aucune place compatible n'est libre)
        Ticket t = parking.entrerAvecAttente(vehicule, ATTENTE_MAX_MS);
        System.out.println("[" + nomThread + "] " + vehicule + " entre, place " + t.getPlace().getNumero());

        // 2. Simulation du temps de stationnement (entre 300 ms et 1500 ms)
        Thread.sleep(ThreadLocalRandom.current().nextInt(300, 1501));

        // 3. Sortie, facturation et réveil des véhicules en attente
        double montant = parking.sortir(vehicule.getImmatriculation());
        System.out.println("[" + nomThread + "] " + vehicule + " sort, payé " + montant + " DH");
        return montant;
    }
}
