package pentabyte.endereza2.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND) // 👈 Esto le avisa a Spring que mande un 404 directo
public class TurnoNoEncontradoException extends RuntimeException {
    public TurnoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}