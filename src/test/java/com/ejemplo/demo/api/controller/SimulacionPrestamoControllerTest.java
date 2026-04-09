package com.ejemplo.demo.api.controller;

import com.ejemplo.demo.api.dto.PrestamoRequest;
import com.ejemplo.demo.api.dto.PrestamoResponse;
import com.ejemplo.demo.domain.service.SimulacionPrestamoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SimulacionPrestamoController.class)
class SimulacionPrestamoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SimulacionPrestamoService simulacionPrestamoService;

    @Test
    @DisplayName("Debe simular un prestamo correctamente")
    void debeSimularUnPrestamoCorrectamente() throws Exception {
        when(simulacionPrestamoService.simular(any(PrestamoRequest.class)))
                .thenReturn(new PrestamoResponse(
                        new BigDecimal("888.49"),
                        new BigDecimal("661.88"),
                        new BigDecimal("10661.88"),
                        Instant.parse("2026-01-01T00:00:00Z")
                ));

        mockMvc.perform(post("/api/v1/simulaciones/prestamo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\":10000,\"tasaAnual\":12,\"meses\":12}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cuotaMensual").value(888.49))
                .andExpect(jsonPath("$.interesTotal").value(661.88))
                .andExpect(jsonPath("$.totalPagar").value(10661.88));
    }

    @Test
    @DisplayName("Debe responder 400 cuando la simulacion es invalida")
    void debeResponder400CuandoLaSimulacionEsInvalida() throws Exception {
        mockMvc.perform(post("/api/v1/simulaciones/prestamo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\":0,\"tasaAnual\":12,\"meses\":12}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALIDATION_ERROR"));
    }
}
