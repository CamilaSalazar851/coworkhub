package com.coworkhub.presentation;

import com.coworkhub.business.BusinessException;
import java.time.Instant;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

// Un solo lugar para todos los errores, siempre con el mismo cuerpo
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Object> business(BusinessException e) {
        return ResponseEntity.status(e.getStatus()).body(body(e.getMessage(), e.getCodigo()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> duplicated(DataIntegrityViolationException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(body("El registro ya existe o esta en uso", "CONFLICTO"));
    }

    // Errores propios de Spring: datos invalidos, JSON mal escrito, ruta inexistente...
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object ignored, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        String message = "No se pudo procesar la solicitud";
        String code = "SOLICITUD";
        if (status.value() == 400) {
            message = "Datos faltantes o con formato invalido";
            code = "VALIDACION";
        } else if (status.value() == 404) {
            message = "El recurso no existe";
            code = "NO_ENCONTRADO";
        }
        return new ResponseEntity<>(body(message, code), headers, status);
    }

    private Map<String, String> body(String error, String codigo) {
        return Map.of("error", error, "codigo", codigo, "timestamp", Instant.now().toString());
    }
}
