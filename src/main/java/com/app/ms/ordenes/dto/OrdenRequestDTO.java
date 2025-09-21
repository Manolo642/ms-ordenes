package com.app.ms.ordenes.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class OrdenRequestDTO {

    private LocalDate fechaCreacion;

    private BigDecimal total;

    private String estado;


}
