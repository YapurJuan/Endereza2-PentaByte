package pentabyte.endereza2.exception;

public class SalaOcupadaException extends RuntimeException {
	// Identificador de versión para la serialización
    private static final long serialVersionUID = 1L;
	
	public SalaOcupadaException(String message) {
		super(message);
	}
}
