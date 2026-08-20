package com.app.ms.ordenes.handler;


import com.app.ms.ordenes.error.ErrorResponse;
import com.app.ms.ordenes.exception.BadRequestException;
import com.app.ms.ordenes.exception.GlobalHandlerException;
import feign.FeignException;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


public class HandlerTest {
    private final GlobalHandlerException handler = new GlobalHandlerException();

    @Test
    void handleTypeMismatchTest() {
        MethodArgumentTypeMismatchException exception = mock(MethodArgumentTypeMismatchException.class);

        when(exception.getName()).thenReturn("idOrden");
        when(exception.getRequiredType()).thenReturn((Class) Long.class);
        when(exception.getValue()).thenReturn("abc");

        ResponseEntity<ErrorResponse> response = handler.handleTypeMismatch(exception);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
        assertEquals("Parametros invalidos", response.getBody().getMessage());
    }

    @Test
    void handleTypeMismatchRequiredTypeNullTest() {
        MethodArgumentTypeMismatchException exception = mock(MethodArgumentTypeMismatchException.class);

        when(exception.getName()).thenReturn("idOrden");
        when(exception.getRequiredType()).thenReturn(null);
        when(exception.getValue()).thenReturn("abc");

        ResponseEntity<ErrorResponse> response = handler.handleTypeMismatch(exception);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
        assertEquals("Parametros invalidos", response.getBody().getMessage());
    }

    @Test
    void handleBadRequestTest() {
        BadRequestException exception = new BadRequestException("El ID de la orden no es válido");

        ResponseEntity<ErrorResponse> response = handler.handleBadRequest(exception);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
        assertEquals("El ID de la orden no es válido", response.getBody().getMessage());
    }

    @Test
    void handleNotFoundTest() {
        EntityNotFoundException exception = new EntityNotFoundException("Orden no encontrada con id: 1");

        ResponseEntity<ErrorResponse> response = handler.handleNotFound(exception);

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getBody().getStatus());
        assertEquals("Envío no encontrado", response.getBody().getMessage());
    }

    @Test
    void handleFeignExceptionTest() {
        FeignException exception = mock(FeignException.class);
        when(exception.getMessage()).thenReturn("Error en ms-envios");

        ResponseEntity<ErrorResponse> response = handler.handleFeignException(exception);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_GATEWAY, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.BAD_GATEWAY.value(), response.getBody().getStatus());
        assertEquals("No se pudo obtener la información de envíos. Servicio ms-envios no disponible.", response.getBody().getMessage());
    }

    @Test
    void handleGenericExceptionTest() {
        Exception exception = new Exception("fallo inesperado");

        ResponseEntity<ErrorResponse> response = handler.handleGenericException(exception);

        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getBody().getStatus());
        assertEquals("Error interno del servidor", response.getBody().getMessage());
    }
}
