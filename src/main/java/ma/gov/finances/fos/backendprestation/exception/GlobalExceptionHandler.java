package ma.gov.finances.fos.backendprestation.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    @ExceptionHandler(ElementNotFoundException.class)
    public ResponseEntity<Object> handleResourceNotFoundException(ElementNotFoundException ex) {
        String message = "Erreur : " + ex.getMessage();
        log.error(message, ex);
        Map<String, Object> body = new HashMap<>();
        body.put("message", message);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }
    @ExceptionHandler(CantProceedException.class)
    public ResponseEntity<Object> handleResourceCantProceedException(CantProceedException ex) {
        String message = "Erreur : " + ex.getMessage();
        log.error(message, ex);
        Map<String, Object> body = new HashMap<>();
        body.put("message", message);
        return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(body);
    }
}
