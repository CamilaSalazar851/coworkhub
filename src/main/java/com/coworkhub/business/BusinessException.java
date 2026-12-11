package com.coworkhub.business;

import org.springframework.http.HttpStatus;
import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {
    private final String codigo;
    private final HttpStatus status;

    public BusinessException(HttpStatus status, String codigo, String message) {
        super(message);
        this.status = status;
        this.codigo = codigo;
    }

    public static BusinessException rule(String codigo, String message) {
        return new BusinessException(HttpStatus.CONFLICT, codigo, message);
    }

    public static BusinessException notFound(String what) {
        return new BusinessException(HttpStatus.NOT_FOUND, "NO_ENCONTRADO", what + " no existe");
    }
}
