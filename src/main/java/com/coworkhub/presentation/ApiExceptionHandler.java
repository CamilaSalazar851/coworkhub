package com.coworkhub.presentation;

import com.coworkhub.business.BusinessException;
import java.time.Instant;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, String>> business(BusinessException e) {
        return ResponseEntity.status(e.getStatus()).body(Map.of(
                "error", e.getMessage(), "codigo", e.getCodigo(), "timestamp", Instant.now().toString()));
    }
}
