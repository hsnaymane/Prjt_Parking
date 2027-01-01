package parking.model;

/** Représente une moto (tarif 5 DH/h). */
public class Moto extends Vehicule {

    public Moto(String immatriculation) {
        super(immatriculation);
    }

    @Override
    public TypeVehicule getType() {
        return TypeVehicule.MOTO;
    }
}
