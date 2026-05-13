package pentabyte.endereza2.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice //agarra todas las excepciones
public class GlobalExceptionHandler {
	@ExceptionHandler(EncargadoOcupadoException.class)
    public ResponseEntity<String> handleEncargadoOcupado(EncargadoOcupadoException ex) {
        // Devuelves el mensaje de tu excepción y un código 409 (Conflict)
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.CONFLICT);
    }
	
	@ExceptionHandler(SalaOcupadaException.class)
    public ResponseEntity<String> handleSalaOcupada(SalaOcupadaException ex) {
        // Devuelves el mensaje de tu excepción y un código 409 (Conflict)
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.CONFLICT);
    }
	
	@ExceptionHandler(CupoInvalidoException.class)
    public ResponseEntity<String> handleCupoInvalido(CupoInvalidoException ex) {
        // Devuelves el mensaje de tu excepción y un código 409 (Conflict)
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.CONFLICT);
    }
}
