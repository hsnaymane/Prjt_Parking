package parking.model;

public class Voiture extends Vehicule {

    public Voiture(String immatriculation) {
        super(immatriculation);
    }

    @Override
    public TypeVehicule getType() {
        return TypeVehicule.VOITURE;
    }
}
