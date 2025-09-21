package com.app.ms.ordenes.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class EnvioResponseDTO {
    private Long idEnvio;

    private Long idOrden;

    private String Estado;
    private LocalDate fechaEstimada;

    private String detalles;
}
