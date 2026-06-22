package com.omega.api_facturacion.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ProductoDTO {

    // ─── Identificación ───
    private Long id;
    private String codigo;
    private String nombre;
    private String descripcion;

    // ─── Precios ───
    private BigDecimal precioUnitario;
    private BigDecimal porcentajeIva;

    // ─── Inventario ───
    private BigDecimal stock;
    private BigDecimal stockMinimo;
    private String unidadMedida;
    private String categoria;

    // ─── Control ───
    private String estado;

    // ─── Auditoría (solo lectura — no se reciben en el request) ───
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    private String usuarioCreacion;
    private String usuarioActualizacion;
}