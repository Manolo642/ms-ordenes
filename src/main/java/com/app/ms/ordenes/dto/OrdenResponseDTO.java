package com.app.ms.ordenes.dto;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class OrdenResponseDTO {


    private Long idOrden;

    private LocalDate fechaCreacion;

    private BigDecimal total;

    private String estado;

    private List<EnvioResponseDTO> envios;

}
