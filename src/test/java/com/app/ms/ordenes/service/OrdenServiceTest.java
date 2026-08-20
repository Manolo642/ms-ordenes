package com.app.ms.ordenes.service;

import com.app.ms.ordenes.dto.EnvioResponseDTO;
import com.app.ms.ordenes.dto.OrdenRequestDTO;
import com.app.ms.ordenes.dto.OrdenResponseDTO;

import com.app.ms.ordenes.entiti.Orden;
import com.app.ms.ordenes.exception.BadRequestException;
import com.app.ms.ordenes.feign.EnviosFeign;
import com.app.ms.ordenes.repository.OrdenRepository;
import feign.FeignException;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrdenServiceTest {

    @Mock
    private OrdenRepository ordenRepository;

    @Mock
    private EnviosFeign enviosFeign;

    @InjectMocks
    private OrdenService ordenService;

    @Test
    @DisplayName("crearOrden debe guardar y retornar DTO")
    void crearOrden_ok() {
        OrdenRequestDTO request = new OrdenRequestDTO();
        request.setEstado("CREADA");
        request.setTotal(BigDecimal.valueOf(150.0));
        request.setFechaCreacion(LocalDate.now());

        Orden ordenGuardada = new Orden();
        ordenGuardada.setIdOrden(1L);
        ordenGuardada.setEstado("CREADA");
        ordenGuardada.setTotal(new BigDecimal("150.0"));
        ordenGuardada.setFechaCreacion(request.getFechaCreacion());

        when(ordenRepository.save(any(Orden.class))).thenReturn(ordenGuardada);

        OrdenResponseDTO result = ordenService.crearOrden(request);

        assertNotNull(result);
        assertEquals(1L, result.getIdOrden());
        assertEquals("CREADA", result.getEstado());
        assertEquals(new BigDecimal("150.0"), result.getTotal());
        assertEquals(request.getFechaCreacion(), result.getFechaCreacion());

        verify(ordenRepository).save(any(Orden.class));
    }

    @Test
    void getAllOrdenes_ok() {
        Orden orden1 = new Orden();
        orden1.setIdOrden(1L);
        orden1.setEstado("CREADA");
        orden1.setTotal(new BigDecimal("100.0"));
        orden1.setFechaCreacion(LocalDate.now());

        Orden orden2 = new Orden();
        orden2.setIdOrden(2L);
        orden2.setEstado("PAGADA");
        orden2.setTotal(new BigDecimal("200.0"));
        orden2.setFechaCreacion(LocalDate.now());

        when(ordenRepository.findAll()).thenReturn(List.of(orden1, orden2));

        List<OrdenResponseDTO> result = ordenService.getAllOrdenes();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).getIdOrden());
        assertEquals("CREADA", result.get(0).getEstado());
        assertEquals(0, result.get(0).getTotal().compareTo(new BigDecimal("100.0")));

        assertEquals(2L, result.get(1).getIdOrden());
        assertEquals("PAGADA", result.get(1).getEstado());
        assertEquals(0, result.get(1).getTotal().compareTo(new BigDecimal("200.0")));
    }

    @Test
    @DisplayName("getAllOrdenes debe retornar lista vacía")
    void getAllOrdenes_empty() {
        when(ordenRepository.findAll()).thenReturn(Collections.emptyList());

        List<OrdenResponseDTO> result = ordenService.getAllOrdenes();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(ordenRepository).findAll();
    }

    @Test
    @DisplayName("getOrdenById debe lanzar BadRequestException cuando id es null")
    void getOrdenById_nullId() {
        BadRequestException ex = assertThrows(
                BadRequestException.class,
                () -> ordenService.getOrdenById(null)
        );

        assertEquals("El ID de la orden no es válido", ex.getMessage());
        verify(ordenRepository, never()).findById(any());
    }

    @Test
    @DisplayName("getOrdenById debe lanzar BadRequestException cuando id es 0")
    void getOrdenById_zeroId() {
        BadRequestException ex = assertThrows(
                BadRequestException.class,
                () -> ordenService.getOrdenById(0L)
        );

        assertEquals("El ID de la orden no es válido", ex.getMessage());
        verify(ordenRepository, never()).findById(any());
    }

    @Test
    @DisplayName("getOrdenById debe lanzar BadRequestException cuando id es negativo")
    void getOrdenById_negativeId() {
        BadRequestException ex = assertThrows(
                BadRequestException.class,
                () -> ordenService.getOrdenById(-1L)
        );

        assertEquals("El ID de la orden no es válido", ex.getMessage());
        verify(ordenRepository, never()).findById(any());
    }

    @Test
    @DisplayName("getOrdenById debe lanzar EntityNotFoundException cuando no existe la orden")
    void getOrdenById_notFound() {
        when(ordenRepository.findById(99L)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(
                EntityNotFoundException.class,
                () -> ordenService.getOrdenById(99L)
        );

        assertEquals("Orden no encontrada con id: 99", ex.getMessage());
        verify(ordenRepository).findById(99L);
        verifyNoInteractions(enviosFeign);
    }

    @Test
    @DisplayName("getOrdenById debe retornar orden con envíos cuando feign responde 200 con body")
    void getOrdenById_ok_withEnvios() {
        Orden orden = new Orden();
        orden.setIdOrden(1L);
        orden.setEstado("CREADA");
        orden.setTotal(BigDecimal.valueOf(300.0));
        orden.setFechaCreacion(LocalDate.now());

        EnvioResponseDTO envio = new EnvioResponseDTO();
        // Ajusta setters según tu DTO real
        // envio.setIdEnvio(10L);

        when(ordenRepository.findById(1L)).thenReturn(Optional.of(orden));
        when(enviosFeign.enviosByOrdenId(1L)).thenReturn(ResponseEntity.ok(List.of(envio)));

        OrdenResponseDTO result = ordenService.getOrdenById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getIdOrden());
        assertEquals("CREADA", result.getEstado());
        assertEquals(0, result.getTotal().compareTo(new BigDecimal("300.0")));
        assertNotNull(result.getEnvios());
        assertEquals(1, result.getEnvios().size());

        verify(ordenRepository).findById(1L);
        verify(enviosFeign).enviosByOrdenId(1L);
    }

    @Test
    @DisplayName("getOrdenById debe retornar orden con lista vacía cuando feign responde sin body")
    void getOrdenById_ok_withoutEnviosBody() {
        Orden orden = new Orden();
        orden.setIdOrden(2L);
        orden.setEstado("PENDIENTE");
        orden.setTotal(BigDecimal.valueOf(500.0));
        orden.setFechaCreacion(LocalDate.now());

        when(ordenRepository.findById(2L)).thenReturn(Optional.of(orden));
        when(enviosFeign.enviosByOrdenId(2L)).thenReturn(new ResponseEntity<>(null, HttpStatus.OK));

        OrdenResponseDTO result = ordenService.getOrdenById(2L);

        assertNotNull(result);
        assertEquals(2L, result.getIdOrden());
        assertNotNull(result.getEnvios());
        assertTrue(result.getEnvios().isEmpty());

        verify(ordenRepository).findById(2L);
        verify(enviosFeign).enviosByOrdenId(2L);
    }

    @Test
    @DisplayName("getOrdenById debe relanzar FeignException cuando falla ms-envios")
    void getOrdenById_feignException() {
        Orden orden = new Orden();
        orden.setIdOrden(3L);
        orden.setEstado("CREADA");
        orden.setTotal(BigDecimal.valueOf(250.0));
        orden.setFechaCreacion(LocalDate.now());

        when(ordenRepository.findById(3L)).thenReturn(Optional.of(orden));

        FeignException feignException = mock(FeignException.class);
        when(feignException.getMessage()).thenReturn("Error en ms-envios");

        when(enviosFeign.enviosByOrdenId(3L)).thenThrow(feignException);

        FeignException ex = assertThrows(
                FeignException.class,
                () -> ordenService.getOrdenById(3L)
        );

        assertEquals("Error en ms-envios", ex.getMessage());
        verify(ordenRepository).findById(3L);
        verify(enviosFeign).enviosByOrdenId(3L);
    }
}