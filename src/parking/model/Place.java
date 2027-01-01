package parking.model;

import java.util.concurrent.locks.ReentrantLock;

/** Une place de parking réservée à un type de véhicule, avec son propre verrou pour tryLock. */
public class Place {

    private final int numero;
    private final TypeVehicule type;
    // volatile : assure la visibilité mémoire immédiate entre threads (ex. interface et Streams)
    private volatile Vehicule vehicule; // null si la place est libre
    // Verrou individuel de la place, utilisé avec tryLock() lors des réservations de groupe
    private final ReentrantLock verrouPlace = new ReentrantLock();

    public Place(int numero, TypeVehicule type) {
        this.numero = numero;
        this.type = type;
    }

    public int getNumero() {
        return numero;
    }

    public TypeVehicule getType() {
        return type;
    }

    public Vehicule getVehicule() {
        return vehicule;
    }

    public ReentrantLock getVerrouPlace() {
        return verrouPlace;
    }

    public boolean estLibre() {
        return vehicule == null;
    }

    /** Vérifie si la place est libre et du bon type pour ce véhicule. */
    public boolean peutAccueillir(Vehicule v) {
        return estLibre() && v.getType() == type;
    }

    public void occuper(Vehicule v) {
        this.vehicule = v;
    }

    public void liberer() {
        this.vehicule = null;
    }

    @Override
    public String toString() {
        return "Place " + numero + " (" + type + ") : "
                + (estLibre() ? "libre" : "occupée par " + vehicule.getImmatriculation());
    }
}
