package parking.model;

/**
 * Types de véhicules acceptés par le parking, avec leur tarif horaire.
 */
public enum TypeVehicule {
    MOTO(5.0),
    VOITURE(10.0),
    CAMION(20.0);

    private final double tarifHoraire;

    TypeVehicule(double tarifHoraire) {
        this.tarifHoraire = tarifHoraire;
    }

    /** @return le tarif en DH par heure */
    public double getTarifHoraire() {
        return tarifHoraire;
    }
}
