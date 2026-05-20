package pentabyte.endereza2.exception;

public class EncargadoOcupadoException extends RuntimeException {
	// Identificador de versión para la serialización
    private static final long serialVersionUID = 1L;
	
	public EncargadoOcupadoException(String message) {
		super(message);
	}
}
