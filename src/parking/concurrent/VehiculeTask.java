package parking.concurrent;

import parking.exception.ParkingException;
import parking.model.Ticket;
import parking.model.Vehicule;
import parking.service.Parking;

import java.util.concurrent.ThreadLocalRandom;
/**
 * Tâche exécutée par un thread : un véhicule entre, stationne un temps aléatoire, puis sort.
 *
 * <p><b>👤 Responsable : Nawal</b> (étape 4 — sur {@code main} après Nada).
 */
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
            Thread.currentThread().interrupt(); // on restaure le statut d'interruption
            System.out.println("[" + nomThread + "] " + vehicule + " interrompu");
        }
    }
    
 // Le véhicule entre, attend, sort, et on renvoie le montant payé
    double stationner() throws ParkingException, InterruptedException {
        String nomThread = Thread.currentThread().getName();

        Ticket t = parking.entrerAvecAttente(vehicule, ATTENTE_MAX_MS);
        System.out.println("[" + nomThread + "] " + vehicule + " entre, place " + t.getPlace().getNumero());

        Thread.sleep(ThreadLocalRandom.current().nextInt(300, 1501));

        double montant = parking.sortir(vehicule.getImmatriculation());
        System.out.println("[" + nomThread + "] " + vehicule + " sort, payé " + montant + " DH");
        return montant;
    }
}
