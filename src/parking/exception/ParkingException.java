package parking.exception;

/** Exception mère de toutes les erreurs métier du parking. */
public class ParkingException extends Exception {
    public ParkingException(String message) {
        super(message);
    }
}
