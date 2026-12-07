package unisys.adm;

/** Thrown when a business rule of the admission process refuses an operation. */
public class AdmissionException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public AdmissionException(String message) {
        super(message);
    }
}
