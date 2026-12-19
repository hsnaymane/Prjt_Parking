package parking.exception;

/** Levée quand on cherche un véhicule absent du parking. */
public class VehiculeIntrouvableException extends ParkingException {
    public VehiculeIntrouvableException(String immatriculation) {
        super("Véhicule introuvable dans le parking : " + immatriculation);
    }
}
