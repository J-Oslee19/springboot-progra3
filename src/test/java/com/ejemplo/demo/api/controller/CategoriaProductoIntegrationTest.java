package com.ejemplo.demo.api.controller;

import com.ejemplo.demo.domain.repository.CategoriaRepository;
import com.ejemplo.demo.domain.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CategoriaProductoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @BeforeEach
    void limpiarDatos() {
        productoRepository.deleteAll();
        categoriaRepository.deleteAll();
    }

    @Test
    @DisplayName("Debe completar CRUD de categorias con JPA")
    void debeCompletarCrudDeCategorias() throws Exception {
        mockMvc.perform(post("/api/v1/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Bebidas\",\"descripcion\":\"Gaseosas y jugos\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nombre").value("Bebidas"));

        Long categoriaId = categoriaRepository.findAll().get(0).getId();

        mockMvc.perform(get("/api/v1/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(put("/api/v1/categorias/{id}", categoriaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Bebidas frias\",\"descripcion\":\"Actualizado\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Bebidas frias"));

        mockMvc.perform(delete("/api/v1/categorias/{id}", categoriaId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/categorias/{id}", categoriaId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("NOT_FOUND"));
    }

    @Test
    @DisplayName("Debe completar CRUD de productos relacionados con categoria")
    void debeCompletarCrudDeProductosRelacionadosConCategoria() throws Exception {
        mockMvc.perform(post("/api/v1/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Bebidas\",\"descripcion\":\"Gaseosas y jugos\"}"))
                .andExpect(status().isCreated());

        Long categoriaId = categoriaRepository.findAll().get(0).getId();

        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sku":"beb-001","nombre":"Jugo de naranja","precio":12.50,"existencias":25,"categoriaId":%d}
                                """.formatted(categoriaId)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.sku").value("BEB-001"))
                .andExpect(jsonPath("$.categoriaId").value(categoriaId))
                .andExpect(jsonPath("$.categoriaNombre").value("Bebidas"));

        Long productoId = productoRepository.findAll().get(0).getId();

        mockMvc.perform(put("/api/v1/productos/{id}", productoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sku":"beb-002","nombre":"Jugo de manzana","precio":15.00,"existencias":10,"categoriaId":%d}
                                """.formatted(categoriaId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sku").value("BEB-002"));

        mockMvc.perform(delete("/api/v1/productos/{id}", productoId))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Debe validar 400 y 404 en categorias y productos")
    void debeValidar400Y404() throws Exception {
        mockMvc.perform(post("/api/v1/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALIDATION_ERROR"));

        mockMvc.perform(get("/api/v1/productos/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("NOT_FOUND"));
    }
}
