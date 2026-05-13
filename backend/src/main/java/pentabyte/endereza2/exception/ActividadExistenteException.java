package pentabyte.endereza2.exception;

public class ActividadExistenteException extends RuntimeException {
	
	// Identificador de versión para la serialización
    private static final long serialVersionUID = 1L;
	
	public ActividadExistenteException(String message) {
		super(message);
	}
}
