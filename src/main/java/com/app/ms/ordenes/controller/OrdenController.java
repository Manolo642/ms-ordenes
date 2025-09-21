package com.app.ms.ordenes.controller;

import com.app.ms.ordenes.dto.OrdenResponseDTO;
import com.app.ms.ordenes.service.OrdenService;
import org.apache.coyote.BadRequestException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping("/app/ordenes")
public class OrdenController {

    private final OrdenService ordenService;

    public OrdenController(OrdenService ordenService){
        this.ordenService = ordenService;
    }


    @GetMapping("/obtenerOrdenes")
    public ResponseEntity<List<OrdenResponseDTO>> obtenerOrdenes(){
            List<OrdenResponseDTO> ordenesList = ordenService.getAllOrdenes();
            if(ordenesList.isEmpty()){
                return ResponseEntity.noContent().build();
            }
            return ResponseEntity.ok(ordenesList);
    }


    @GetMapping("/obtenerOrdenById/{idOrden}")
    public ResponseEntity<OrdenResponseDTO> obtenerOrdenById(@PathVariable Long idOrden) throws BadRequestException {
            OrdenResponseDTO ordenDTO = ordenService.getOrdenById(idOrden);
            return ResponseEntity.ok(ordenDTO);
    }


}
