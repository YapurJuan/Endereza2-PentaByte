package pentabyte.endereza2.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

//SI SE HACEN MUCHAS EXCEPCIONES IMPLEMENTAR JERARQUIA CON UNA EXCEPCION MAS GENERICA Y QUE TODAS HEREDEN DE ESA

@ControllerAdvice //agarra todas las excepciones
public class GlobalExceptionHandler {

    // Si lanzas 'ActividadYaExisteException', este método la captura
	@ExceptionHandler(ActividadExistenteException.class)
	public ResponseEntity<Map<String, String>> handleActividadExistente(ActividadExistenteException ex) {
	    Map<String, String> error = new HashMap<>();
	    error.put("message", ex.getMessage()); // Metemos el mensaje dentro de la clave "message"
	    return new ResponseEntity<>(error, HttpStatus.CONFLICT);
	}

    @ExceptionHandler(EncargadoOcupadoException.class)
    public ResponseEntity<Map<String, String>> handleEncargadoOcupado(EncargadoOcupadoException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("message", ex.getMessage());
        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }
	
	@ExceptionHandler(SalaOcupadaException.class)
    public ResponseEntity<Map<String, String>> handleSalaOcupada(SalaOcupadaException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("message", ex.getMessage());
        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }
	
	@ExceptionHandler(CupoInvalidoException.class)
    public ResponseEntity<Map<String, String>> handleCupoInvalido(CupoInvalidoException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("message", ex.getMessage());
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    // Si lanzas 'CostoSuscripcionInvalidoException', este método la captura
	@ExceptionHandler(CostoSuscripcionInvalidoException.class)
	public ResponseEntity<Map<String, String>> handleCostoSuscripcionInvalido(CostoSuscripcionInvalidoException ex) {
	    Map<String, String> error = new HashMap<>();
	    error.put("message", ex.getMessage());
	    return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
	}
	
	@ExceptionHandler(TurnoNoEncontradoException.class)
    public ResponseEntity<Object> manejarTurnoNoEncontrado(TurnoNoEncontradoException ex) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.NOT_FOUND.value());
        body.put("error", "Not Found");
        body.put("message", ex.getMessage());

        return new ResponseEntity<>(body, HttpStatus.NOT_FOUND); // Retorna un 404 real
	}
	
	@ExceptionHandler(ActividadNoEncontradaException.class)
    public ResponseEntity<Map<String, String>> handleActividadNoEncontrada(ActividadNoEncontradaException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("message", ex.getMessage());
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }
    
    //maneja errores de validation
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> manejarErroresValidacion(MethodArgumentNotValidException ex) {
        Map<String, String> errores = new HashMap<>();
        
        ex.getBindingResult().getFieldErrors().forEach(error -> {
            errores.put(error.getField(), error.getDefaultMessage());
        });
        
        // Devuelve un JSON tipo: {"nombre": "El nombre no puede estar vacío", "costo": "debe ser positivo"}
        return new ResponseEntity<>(errores, HttpStatus.BAD_REQUEST);
    }
    // Puedes añadir más @ExceptionHandler para otros errores (ej: actividad no encontrada)
}