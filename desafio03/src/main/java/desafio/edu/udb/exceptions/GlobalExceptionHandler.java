package desafio.edu.udb.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

// NUEVAS IMPORTACIONES
import java.util.NoSuchElementException;
import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    // 1. Captura tus excepciones manuales (como el error de cupos de la reserva)
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgumentException(IllegalArgumentException ex) {
        Map<String, String> response = new HashMap<>();
        response.put("message", ex.getMessage());
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    // 2. Captura AUTOMÁTICAMENTE los fallos de @Valid (Negativos, Edad menor a 16, etc.)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> response = new HashMap<>();

        // Obtenemos el primer error de validación que encuentre
        FieldError firstError = ex.getBindingResult().getFieldErrors().stream().findFirst().orElse(null);

        if (firstError != null) {
            // Mandamos el mensaje exacto que configuramos en la anotación
            response.put("message", firstError.getDefaultMessage());
        } else {
            response.put("message", "Error de validación en los datos enviados.");
        }

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    // ==========================================
    // NUEVOS MANEJADORES PARA EL ERROR 404
    // ==========================================

    // 3. Captura cuando haces un .get() sobre un Optional vacío de Java (Causa del Error 500 que tenías)
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> handleNoSuchElementException(NoSuchElementException ex) {
        Map<String, String> response = new HashMap<>();
        response.put("error", "Not Found");
        response.put("message", "El recurso solicitado no existe.");
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND); // Retorna HTTP 404
    }

    // 4. Captura una excepción personalizada si decides lanzarla con un "throw new ResourceNotFoundException(...)"
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleResourceNotFoundException(ResourceNotFoundException ex) {
        Map<String, String> response = new HashMap<>();
        response.put("error", "Not Found");
        response.put("message", ex.getMessage());
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND); // Retorna HTTP 404
    }
}