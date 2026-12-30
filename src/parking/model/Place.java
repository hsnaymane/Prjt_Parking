package parking.model;

/**
 * Une place de parking, réservée à un type de véhicule.
 * <p>
 * ⚠ Cette classe n'est PAS thread-safe : la protection contre la double
 * attribution est gérée dans {@code Parking} (partie Synchronisation).
 */
public class Place {

    private final int numero;
    private final TypeVehicule type;
    private volatile Vehicule vehicule; // null si la place est libre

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
