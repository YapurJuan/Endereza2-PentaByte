package pentabyte.endereza2.exception;

public class CupoInvalidoException extends RuntimeException {
	// Identificador de versión para la serialización
    private static final long serialVersionUID = 1L;
	
	public CupoInvalidoException(String message) {
		super(message);
	}
}
