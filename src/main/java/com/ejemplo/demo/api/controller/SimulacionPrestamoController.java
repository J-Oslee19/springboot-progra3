package com.ejemplo.demo.api.controller;

import com.ejemplo.demo.api.dto.PrestamoRequest;
import com.ejemplo.demo.api.dto.PrestamoResponse;
import com.ejemplo.demo.domain.service.SimulacionPrestamoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/simulaciones")
@Tag(name = "Simulaciones", description = "Endpoints de simulacion de negocio")
public class SimulacionPrestamoController {

    private final SimulacionPrestamoService simulacionPrestamoService;

    public SimulacionPrestamoController(SimulacionPrestamoService simulacionPrestamoService) {
        this.simulacionPrestamoService = simulacionPrestamoService;
    }

    @PostMapping("/prestamo")
    @Operation(summary = "Simular un prestamo con cuota fija")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Simulacion realizada correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos o regla de negocio incumplida")
    })
    public ResponseEntity<PrestamoResponse> simularPrestamo(@Valid @RequestBody PrestamoRequest request) {
        return ResponseEntity.ok(simulacionPrestamoService.simular(request));
    }
}
