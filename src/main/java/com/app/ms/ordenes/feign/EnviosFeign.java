package com.app.ms.ordenes.feign;

import com.app.ms.ordenes.dto.EnvioResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "ms-envios", url = "http://localhost:8082")
public interface EnviosFeign {

    @GetMapping("/api/enviosByOrdenId/{id_Orden}")
    public ResponseEntity<List<EnvioResponseDTO>> enviosByOrdenId(@PathVariable Long id_Orden);

}
