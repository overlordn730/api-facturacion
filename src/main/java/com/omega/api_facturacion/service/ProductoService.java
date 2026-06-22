package com.omega.api_facturacion.service;

import com.omega.api_facturacion.dto.ProductoDTO;
import com.omega.api_facturacion.model.Producto;
import com.omega.api_facturacion.repository.ProductoRepository;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final ModelMapper modelMapper;

    public ProductoService(ProductoRepository productoRepository, ModelMapper modelMapper) {
        this.productoRepository = productoRepository;
        this.modelMapper = modelMapper;
    }

    public ProductoDTO registrarProducto(ProductoDTO productoDTO) {

        if (productoRepository.findByCodigo(productoDTO.getCodigo()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un producto con el código: " + productoDTO.getCodigo()
            );
        }

        if (productoDTO.getPorcentajeIva() == null) {
            productoDTO.setPorcentajeIva(calcularIvaPorCategoria(productoDTO.getCategoria()));
        }
        if (productoDTO.getEstado() == null) {
            productoDTO.setEstado("A");
        }
        if (productoDTO.getStock() == null) {
            productoDTO.setStock(BigDecimal.ZERO);
        }
        if (productoDTO.getStockMinimo() == null) {
            productoDTO.setStockMinimo(BigDecimal.ZERO);
        }
        if (productoDTO.getUnidadMedida() == null) {
            productoDTO.setUnidadMedida("UNIDAD");
        }

        productoDTO.setUsuarioCreacion("SISTEMA");

        Producto producto = modelMapper.map(productoDTO, Producto.class);
        return modelMapper.map(productoRepository.save(producto), ProductoDTO.class);
    }

    // estado: "A" = activos, "I" = inactivos, null o "TODOS" = todos
    public List<ProductoDTO> obtenerProductos(String estado) {
        List<Producto> productos;

        if (estado == null || estado.equalsIgnoreCase("TODOS")) {
            productos = productoRepository.findAll();
        } else {
            String estadoUpper = estado.toUpperCase();
            if (!estadoUpper.equals("A") && !estadoUpper.equals("I")) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Estado inválido. Use: A (activo), I (inactivo) o TODOS"
                );
            }
            productos = productoRepository.findByEstado(estadoUpper);
        }

        return productos.stream()
                .map(producto -> modelMapper.map(producto, ProductoDTO.class))
                .toList();
    }

    public ProductoDTO obtenerPorId(Long id) {
        return productoRepository.findById(id)
                .map(producto -> modelMapper.map(producto, ProductoDTO.class))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Producto no encontrado con ID: " + id
                ));
    }

    public ProductoDTO actualizarProducto(Long id, ProductoDTO productoDTO) {
        Producto productoDB = productoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Producto no encontrado con ID: " + id
                ));

        productoDB.setCodigo(productoDTO.getCodigo());
        productoDB.setNombre(productoDTO.getNombre());
        productoDB.setDescripcion(productoDTO.getDescripcion());
        productoDB.setPrecioUnitario(productoDTO.getPrecioUnitario());
        productoDB.setStock(productoDTO.getStock());
        productoDB.setStockMinimo(productoDTO.getStockMinimo());
        productoDB.setUnidadMedida(productoDTO.getUnidadMedida());
        productoDB.setCategoria(productoDTO.getCategoria());
        productoDB.setPorcentajeIva(productoDTO.getPorcentajeIva() != null
                ? productoDTO.getPorcentajeIva()
                : calcularIvaPorCategoria(productoDTO.getCategoria()));
        productoDB.setUsuarioActualizacion("SISTEMA");

        return modelMapper.map(productoRepository.save(productoDB), ProductoDTO.class);
    }

    public ProductoDTO cambiarEstado(Long id, String nuevoEstado) {
        String estadoUpper = nuevoEstado.toUpperCase();

        if (!estadoUpper.equals("A") && !estadoUpper.equals("I")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Estado inválido. Use: A (activo) o I (inactivo)"
            );
        }

        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Producto no encontrado con ID: " + id
                ));

        if (estadoUpper.equals(producto.getEstado())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El producto ya se encuentra en estado: " + estadoUpper
            );
        }

        producto.setEstado(estadoUpper);
        producto.setUsuarioActualizacion("SISTEMA");

        return modelMapper.map(productoRepository.save(producto), ProductoDTO.class);
    }

    public void eliminarProducto(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Producto no encontrado con ID: " + id
                ));

        // A futuro: verificar que no tenga facturas asociadas antes de eliminar

        productoRepository.delete(producto);
    }

    private BigDecimal calcularIvaPorCategoria(String categoria) {
        if (categoria == null) return BigDecimal.TEN;

        return switch (categoria.toUpperCase()) {
            case "ALIMENTOS", "MEDICAMENTOS" -> new BigDecimal("5");
            case "CANASTA_BASICA", "EXENTO"  -> BigDecimal.ZERO;
            default                           -> BigDecimal.TEN;
        };
    }
}