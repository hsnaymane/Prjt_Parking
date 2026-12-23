package parking.concurrent;

import parking.model.Vehicule;
import parking.service.Parking;

/**
 * Tâche exécutée par un thread : un véhicule entre, stationne un temps aléatoire, puis sort.
 *
 * <p><b>👤 Responsable : Nawal</b> (étape 4 — sur {@code main} après Nada).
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
        // TODO (Nawal) :
        //  1. Récupérer Thread.currentThread().getName() pour préfixer les affichages console.
        //  2. Appeler parking.entrer(vehicule) et afficher le ticket + la place obtenue.
        //  3. Thread.sleep(durée aléatoire entre 300 et 1500 ms avec ThreadLocalRandom) pour simuler le stationnement.
        //  4. Appeler parking.sortir(vehicule.getImmatriculation()) et afficher le montant payé.
        //  5. Gérer ParkingException (ex. parking plein) et InterruptedException (Thread.currentThread().interrupt()).
        throw new UnsupportedOperationException("À implémenter par Nawal");
    }
}
