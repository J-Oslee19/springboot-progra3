package com.ejemplo.demo.domain.service;

import com.ejemplo.demo.api.dto.ProductoRequest;
import com.ejemplo.demo.api.dto.ProductoResponse;
import com.ejemplo.demo.api.exception.ResourceNotFoundException;
import com.ejemplo.demo.domain.model.Categoria;
import com.ejemplo.demo.domain.model.Producto;
import com.ejemplo.demo.domain.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaService categoriaService;

    public ProductoService(ProductoRepository productoRepository, CategoriaService categoriaService) {
        this.productoRepository = productoRepository;
        this.categoriaService = categoriaService;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listar() {
        return productoRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id) {
        return toResponse(buscarEntidad(id));
    }

    public ProductoResponse crear(ProductoRequest request) {
        validarSkuDisponible(request.sku(), null);
        Categoria categoria = categoriaService.buscarEntidad(request.categoriaId());
        Producto producto = new Producto(
                request.sku().trim().toUpperCase(),
                request.nombre().trim(),
                request.precio(),
                request.existencias(),
                categoria
        );
        return toResponse(productoRepository.save(producto));
    }

    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        Producto producto = buscarEntidad(id);
        validarSkuDisponible(request.sku(), id);
        Categoria categoria = categoriaService.buscarEntidad(request.categoriaId());
        producto.setSku(request.sku().trim().toUpperCase());
        producto.setNombre(request.nombre().trim());
        producto.setPrecio(request.precio());
        producto.setExistencias(request.existencias());
        producto.setCategoria(categoria);
        return toResponse(producto);
    }

    public void eliminar(Long id) {
        Producto producto = buscarEntidad(id);
        productoRepository.delete(producto);
    }

    private Producto buscarEntidad(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el producto con id " + id));
    }

    private void validarSkuDisponible(String sku, Long idActual) {
        String normalizado = sku.trim();
        boolean existe = idActual == null
                ? productoRepository.existsBySkuIgnoreCase(normalizado)
                : productoRepository.existsBySkuIgnoreCaseAndIdNot(normalizado, idActual);
        if (existe) {
            throw new IllegalArgumentException("Ya existe un producto con ese SKU");
        }
    }

    private ProductoResponse toResponse(Producto producto) {
        Categoria categoria = producto.getCategoria();
        return new ProductoResponse(
                producto.getId(),
                producto.getSku(),
                producto.getNombre(),
                producto.getPrecio(),
                producto.getExistencias(),
                categoria.getId(),
                categoria.getNombre(),
                producto.getCreadoEn(),
                producto.getActualizadoEn()
        );
    }
}
