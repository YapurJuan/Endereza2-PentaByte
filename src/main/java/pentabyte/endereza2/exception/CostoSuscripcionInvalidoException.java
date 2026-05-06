package pentabyte.endereza2.exception;

public class CostoSuscripcionInvalidoException extends RuntimeException {
	// Identificador de versión para la serialización
    private static final long serialVersionUID = 1L;
	
	public CostoSuscripcionInvalidoException(String message) {
		super(message);
	}
}

