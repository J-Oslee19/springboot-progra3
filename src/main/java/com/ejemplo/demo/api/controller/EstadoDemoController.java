package com.ejemplo.demo.api.controller;

import com.ejemplo.demo.api.dto.EstadoDemoResponse;
import com.ejemplo.demo.domain.service.EstadoManualService;
import com.ejemplo.demo.domain.service.EstadoSingletonService;
import com.ejemplo.demo.generated.api.DemoEstadoApi;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EstadoDemoController implements DemoEstadoApi {

    private final EstadoSingletonService estadoSingletonService;

    public EstadoDemoController(EstadoSingletonService estadoSingletonService) {
        this.estadoSingletonService = estadoSingletonService;
    }

    @Override
    public ResponseEntity<EstadoDemoResponse> actualizarSingleton(@PathVariable("valor") Integer valor) {
        return ResponseEntity.ok(new EstadoDemoResponse("singleton", estadoSingletonService.actualizar(valor)));
    }

    @Override
    public ResponseEntity<EstadoDemoResponse> obtenerSingleton() {
        return ResponseEntity.ok(new EstadoDemoResponse("singleton", estadoSingletonService.obtener()));
    }

    @Override
    public ResponseEntity<EstadoDemoResponse> reiniciarSingleton() {
        return ResponseEntity.ok(new EstadoDemoResponse("singleton", estadoSingletonService.reiniciar()));
    }

    @Override
    public ResponseEntity<EstadoDemoResponse> actualizarManual(@PathVariable("valor") Integer valor) {
        EstadoManualService estadoManualService = new EstadoManualService();
        return ResponseEntity.ok(new EstadoDemoResponse("manual", estadoManualService.actualizar(valor)));
    }

    @Override
    public ResponseEntity<EstadoDemoResponse> obtenerManual() {
        EstadoManualService estadoManualService = new EstadoManualService();
        return ResponseEntity.ok(new EstadoDemoResponse("manual", estadoManualService.obtener()));
    }
}
