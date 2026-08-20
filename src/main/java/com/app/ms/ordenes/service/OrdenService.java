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
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Log4j2
@Service
public class OrdenService {

    private final OrdenRepository ordenRepository;
    private final EnviosFeign enviosFeign;

    public OrdenService(OrdenRepository ordenRepository, EnviosFeign
                         enviosFeign)
    {
        this.ordenRepository = ordenRepository;
        this.enviosFeign = enviosFeign;
    }

    /*
    SOLO PARA VALIDAR EN CASO DE QUE NECESITEMOS CADENA Y MANDEN UN NUMERO
    if (nombre == null || nombre.trim().isEmpty()) {
        throw new BadRequestException("El nombre no puede estar vacío.");
    }

    if (nombre.matches("\\d+")) {
        throw new BadRequestException("El nombre no puede ser solo numérico.");
    }



     */


    public OrdenResponseDTO crearOrden(OrdenRequestDTO requestDTO){
        Orden orden = new Orden();

        orden.setEstado(requestDTO.getEstado());
        orden.setTotal(requestDTO.getTotal());
        orden.setFechaCreacion(requestDTO.getFechaCreacion());

        orden = ordenRepository.save(orden);

        OrdenResponseDTO responseDTO = new OrdenResponseDTO();

        responseDTO.setIdOrden(orden.getIdOrden());
        responseDTO.setEstado(orden.getEstado());
        responseDTO.setTotal(orden.getTotal());
        responseDTO.setFechaCreacion(orden.getFechaCreacion());
        return  responseDTO;
    }

    public List<OrdenResponseDTO>  getAllOrdenes(){
        List<OrdenResponseDTO> orResponseList = new ArrayList<>();
        List<Orden> ordenesList = ordenRepository.findAll();
        orResponseList = ordenesList.stream().map(
                item ->{
                    OrdenResponseDTO response = new OrdenResponseDTO();
                    response.setIdOrden(item.getIdOrden());
                    response.setTotal(item.getTotal());
                    response.setFechaCreacion(item.getFechaCreacion());
                    response.setEstado(item.getEstado());
                    return  response;
                }
        ).toList();
        return  orResponseList;
    }

    public OrdenResponseDTO getOrdenById(Long idOrden){

        if (idOrden == null || idOrden <= 0) {
            throw new BadRequestException("El ID de la orden no es válido");
        }

        // Buscar orden
        Orden orden = ordenRepository.findById(idOrden)
                .orElseThrow(() -> new EntityNotFoundException("Orden no encontrada con id: " + idOrden));


        List<EnvioResponseDTO> envios = new ArrayList<>();
        try {
            ResponseEntity<List<EnvioResponseDTO>> response = enviosFeign.enviosByOrdenId(idOrden);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                envios = response.getBody();
            }
        } catch (FeignException ex) {
            log.error("Error al obtener envíos desde ms-envios: {}", ex.getMessage(), ex);
            throw ex; // ← así lo tomará el ControllerAdvice correctamente
        }

        OrdenResponseDTO responseDTO = new OrdenResponseDTO();
        responseDTO.setEnvios(envios);

        responseDTO.setIdOrden(orden.getIdOrden());
        responseDTO.setEstado(orden.getEstado());
        responseDTO.setTotal(orden.getTotal());
        responseDTO.setFechaCreacion(orden.getFechaCreacion());
        return responseDTO;
    }

}
