package pentabyte.endereza2.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ActividadNoEncontradaException extends RuntimeException {

    public ActividadNoEncontradaException(String message) {
        super(message);
    }
}