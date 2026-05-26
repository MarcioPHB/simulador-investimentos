package com.caixaverso.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.List;
import java.util.Map;

/**
 * Garante que falhas de validacao retornem HTTP 400 com lista de erros,
 * em vez de HTTP 500 (comportamento padrao sem este mapper).
 */
@Provider
public class ValidationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        List<Map<String, String>> errors = exception.getConstraintViolations()
                .stream()
                .map(cv -> {
                    String[] parts = cv.getPropertyPath().toString().split("\\.");
                    String field = parts[parts.length - 1];
                    return Map.of("campo", field, "mensagem", cv.getMessage());
                })
                .toList();

        return Response.status(Response.Status.BAD_REQUEST)
                .entity(Map.of("erros", errors))
                .build();
    }
}
