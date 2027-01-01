package parking.model;

/** Représente une voiture (tarif 10 DH/h). */
public class Voiture extends Vehicule {

    public Voiture(String immatriculation) {
        super(immatriculation);
    }

    @Override
    public TypeVehicule getType() {
        return TypeVehicule.VOITURE;
    }
}
