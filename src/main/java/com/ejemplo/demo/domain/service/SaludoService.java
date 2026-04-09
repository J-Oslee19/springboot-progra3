package com.ejemplo.demo.domain.service;

import com.ejemplo.demo.api.dto.SaludoResponse;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class SaludoService {

    public SaludoResponse crearSaludo(String nombre) {
        String nombreNormalizado = normalizarNombre(nombre);
        String mensaje = "Hola, %s. Bienvenido a Spring Boot 3!".formatted(nombreNormalizado);
        return new SaludoResponse(mensaje, Instant.now());
    }

    String normalizarNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return "Mundo";
        }

        String texto = nombre.trim().replaceAll("\\s+", " ");

        if (texto.matches(".*\\d.*")) {
            throw new IllegalArgumentException("El nombre no puede contener numeros");
        }

        String[] partes = texto.split(" ");
        StringBuilder resultado = new StringBuilder();

        for (int i = 0; i < partes.length; i++) {
            String parte = partes[i];
            if (parte.isBlank()) {
                continue;
            }

            String normalizada = parte.substring(0, 1).toUpperCase() + parte.substring(1).toLowerCase();
            if (i > 0) {
                resultado.append(' ');
            }
            resultado.append(normalizada);
        }

        return resultado.toString();
    }
}
