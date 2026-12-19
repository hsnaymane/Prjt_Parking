package parking.concurrent;

import parking.model.Vehicule;
import parking.service.Parking;

/**
 * Tâche exécutée par un thread : un véhicule entre, stationne un temps aléatoire, puis sort.
 *
 * <p><b>👤 Responsable : Manar</b> (étape 4).
 */
public class VehiculeTask implements Runnable {

    private final Parking parking;
    private final Vehicule vehicule;

    public VehiculeTask(Parking parking, Vehicule vehicule) {
        this.parking = parking;
        this.vehicule = vehicule;
    }

    @Override
    public void run() {
        // TODO (Manar) :
        //  1. parking.entrer(vehicule) + afficher le ticket (avec Thread.currentThread().getName())
        //  2. Thread.sleep(durée aléatoire) pour simuler le stationnement
        //  3. parking.sortir(vehicule.getImmatriculation()) + afficher le montant
        //  4. gérer ParkingException et InterruptedException
        throw new UnsupportedOperationException("À implémenter par Manar");
    }
}
