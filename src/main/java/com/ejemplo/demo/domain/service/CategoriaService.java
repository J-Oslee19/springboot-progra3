package com.ejemplo.demo.domain.service;

import com.ejemplo.demo.api.dto.CategoriaRequest;
import com.ejemplo.demo.api.dto.CategoriaResponse;
import com.ejemplo.demo.api.exception.ResourceNotFoundException;
import com.ejemplo.demo.domain.model.Categoria;
import com.ejemplo.demo.domain.repository.CategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        return categoriaRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoriaResponse obtener(Long id) {
        return toResponse(buscarEntidad(id));
    }

    public CategoriaResponse crear(CategoriaRequest request) {
        validarNombreDisponible(request.nombre(), null);
        Categoria categoria = new Categoria(request.nombre().trim(), limpiarTextoOpcional(request.descripcion()));
        return toResponse(categoriaRepository.save(categoria));
    }

    public CategoriaResponse actualizar(Long id, CategoriaRequest request) {
        Categoria categoria = buscarEntidad(id);
        validarNombreDisponible(request.nombre(), id);
        categoria.setNombre(request.nombre().trim());
        categoria.setDescripcion(limpiarTextoOpcional(request.descripcion()));
        return toResponse(categoria);
    }

    public void eliminar(Long id) {
        Categoria categoria = buscarEntidad(id);
        categoriaRepository.delete(categoria);
    }

    Categoria buscarEntidad(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la categoria con id " + id));
    }

    private void validarNombreDisponible(String nombre, Long idActual) {
        String normalizado = nombre.trim();
        boolean existe = idActual == null
                ? categoriaRepository.existsByNombreIgnoreCase(normalizado)
                : categoriaRepository.existsByNombreIgnoreCaseAndIdNot(normalizado, idActual);
        if (existe) {
            throw new IllegalArgumentException("Ya existe una categoria con ese nombre");
        }
    }

    private String limpiarTextoOpcional(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }

    private CategoriaResponse toResponse(Categoria categoria) {
        return new CategoriaResponse(
                categoria.getId(),
                categoria.getNombre(),
                categoria.getDescripcion(),
                categoria.getCreadoEn(),
                categoria.getActualizadoEn()
        );
    }
}
