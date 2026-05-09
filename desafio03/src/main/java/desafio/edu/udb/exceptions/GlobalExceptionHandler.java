package desafio.edu.udb.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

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
            // Mandamos el mensaje exacto que configuramos en la anotación (ej: "Debes ser mayor de 16 años para registrarte")
            response.put("message", firstError.getDefaultMessage());
        } else {
            response.put("message", "Error de validación en los datos enviados.");
        }

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }
}