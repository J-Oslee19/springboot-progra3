package com.ejemplo.demo.api.controller;

import com.ejemplo.demo.api.dto.PrestamoRequest;
import com.ejemplo.demo.api.dto.PrestamoResponse;
import com.ejemplo.demo.domain.service.SimulacionPrestamoService;
import com.ejemplo.demo.generated.api.SimulacionesApi;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SimulacionPrestamoController implements SimulacionesApi {

    private final SimulacionPrestamoService simulacionPrestamoService;

    public SimulacionPrestamoController(SimulacionPrestamoService simulacionPrestamoService) {
        this.simulacionPrestamoService = simulacionPrestamoService;
    }

    @Override
    public ResponseEntity<PrestamoResponse> simularPrestamo(@Valid @RequestBody PrestamoRequest prestamoRequest) {
        return ResponseEntity.ok(simulacionPrestamoService.simular(prestamoRequest));
    }
}
