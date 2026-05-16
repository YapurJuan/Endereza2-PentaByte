package pentabyte.endereza2.exception;

import pentabyte.endereza2.dto.GenericResponseDTO;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ActividadExistenteException.class)
    public ResponseEntity<GenericResponseDTO> handleActividadExistente(ActividadExistenteException ex) {
        return new ResponseEntity<>(GenericResponseDTO.error(ex.getMessage()), HttpStatus.CONFLICT);
    }
    
    @ExceptionHandler(CostoSuscripcionInvalidoException.class)
    public ResponseEntity<GenericResponseDTO> handleCostoSuscripcionInvalido(CostoSuscripcionInvalidoException ex) {
        return new ResponseEntity<>(GenericResponseDTO.error(ex.getMessage()), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<GenericResponseDTO> handleRuntimeException(RuntimeException ex) {
        return new ResponseEntity<>(GenericResponseDTO.error(ex.getMessage()), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<GenericResponseDTO> handleGeneralException(Exception ex) {
        return new ResponseEntity<>(GenericResponseDTO.error("Error interno del servidor: " + ex.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> manejarErroresValidacion(MethodArgumentNotValidException ex) {
        Map<String, String> errores = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> {
            errores.put(error.getField(), error.getDefaultMessage());
        });
        return new ResponseEntity<>(errores, HttpStatus.BAD_REQUEST);
    }
}