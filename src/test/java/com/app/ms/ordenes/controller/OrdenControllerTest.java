package com.app.ms.ordenes.controller;


import com.app.ms.ordenes.dto.OrdenResponseDTO;
import com.app.ms.ordenes.exception.BadRequestException;
import com.app.ms.ordenes.service.OrdenService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;

import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import java.util.List;

import static org.mockito.Mockito.when;

@WebMvcTest(OrdenController.class)
public class OrdenControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrdenService ordenService;

    @Test
    @DisplayName("obtenerOrdenes debe retornar 200 cuando hay órdenes")
    void obtenerOrdenes_ok() throws Exception {
        OrdenResponseDTO orden = new OrdenResponseDTO();

        when(ordenService.getAllOrdenes()).thenReturn(List.of(orden));

        mockMvc.perform(get("/app/ordenes/obtenerOrdenes")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("obtenerOrdenes debe retornar 204 cuando no hay órdenes")
    void obtenerOrdenes_noContent() throws Exception {
        when(ordenService.getAllOrdenes()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/app/ordenes/obtenerOrdenes")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("obtenerOrdenById debe retornar 200 cuando existe la orden")
    void obtenerOrdenById_ok() throws Exception {
        OrdenResponseDTO orden = new OrdenResponseDTO();

        when(ordenService.getOrdenById(1L)).thenReturn(orden);

        mockMvc.perform(get("/app/ordenes/obtenerOrdenById/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("obtenerOrdenById debe retornar 400 cuando el service lanza BadRequestException")
    void obtenerOrdenById_badRequest() throws Exception {
        when(ordenService.getOrdenById(0L))
                .thenThrow(new BadRequestException("idOrden invalido"));

        mockMvc.perform(get("/app/ordenes/obtenerOrdenById/0")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }
}
