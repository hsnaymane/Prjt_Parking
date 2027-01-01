package parking.model;

/** Représente un camion (tarif 20 DH/h). */
public class Camion extends Vehicule {

    public Camion(String immatriculation) {
        super(immatriculation);
    }

    @Override
    public TypeVehicule getType() {
        return TypeVehicule.CAMION;
    }
}
