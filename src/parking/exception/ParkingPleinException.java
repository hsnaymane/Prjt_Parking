package parking.exception;

import parking.model.TypeVehicule;

/** Levée quand aucune place libre n'existe pour ce type de véhicule. */
public class ParkingPleinException extends ParkingException {
    public ParkingPleinException(TypeVehicule type) {
        super("Aucune place libre pour le type " + type);
    }
}
