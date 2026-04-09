package com.ejemplo.demo.domain.service;

import com.ejemplo.demo.api.dto.PrestamoRequest;
import com.ejemplo.demo.api.dto.PrestamoResponse;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.Instant;

@Service
public class SimulacionPrestamoService {

    private static final MathContext MC = new MathContext(20, RoundingMode.HALF_UP);
    private static final BigDecimal DOCE = BigDecimal.valueOf(12);
    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    public PrestamoResponse simular(PrestamoRequest request) {
        validarReglasDeNegocio(request);

        BigDecimal monto = request.monto();
        BigDecimal tasaMensual = request.tasaAnual().divide(DOCE, 12, RoundingMode.HALF_UP)
                .divide(CIEN, 12, RoundingMode.HALF_UP);
        int meses = request.meses();

        BigDecimal cuotaMensual;
        if (tasaMensual.compareTo(BigDecimal.ZERO) == 0) {
            cuotaMensual = monto.divide(BigDecimal.valueOf(meses), 2, RoundingMode.HALF_UP);
        } else {
            BigDecimal factor = BigDecimal.ONE.add(tasaMensual).pow(meses, MC);
            BigDecimal numerador = monto.multiply(tasaMensual.multiply(factor, MC), MC);
            BigDecimal denominador = factor.subtract(BigDecimal.ONE, MC);

            if (denominador.compareTo(BigDecimal.ZERO) == 0) {
                throw new IllegalArgumentException("No fue posible calcular la cuota del prestamo");
            }

            cuotaMensual = numerador.divide(denominador, 2, RoundingMode.HALF_UP);
        }

        BigDecimal totalPagar = cuotaMensual.multiply(BigDecimal.valueOf(meses)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal interesTotal = totalPagar.subtract(monto).setScale(2, RoundingMode.HALF_UP);

        return new PrestamoResponse(
                cuotaMensual.setScale(2, RoundingMode.HALF_UP),
                interesTotal,
                totalPagar,
                Instant.now()
        );
    }

    private void validarReglasDeNegocio(PrestamoRequest request) {
        if (request.monto() != null && request.monto().compareTo(BigDecimal.valueOf(1_000_000)) > 0) {
            throw new IllegalArgumentException("El monto no puede exceder 1000000");
        }
        if (request.tasaAnual() != null && request.tasaAnual().compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("La tasa anual no puede exceder 100");
        }
    }
}
