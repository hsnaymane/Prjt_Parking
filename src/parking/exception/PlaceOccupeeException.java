package parking.exception;

/** Levée quand on tente d'attribuer une place déjà occupée. */
public class PlaceOccupeeException extends ParkingException {
    public PlaceOccupeeException(int numeroPlace) {
        super("La place " + numeroPlace + " est déjà occupée");
    }
}
