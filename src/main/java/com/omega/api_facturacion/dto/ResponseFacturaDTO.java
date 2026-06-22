package com.omega.api_facturacion.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ResponseFacturaDTO {
    private Long id;
    private String numeroFactura;
    private String timbrado;
    private LocalDate fechaEmision;
    private LocalDate fechaVencimiento;

    // Cliente
    private String nombreCliente;
    private String rucCiCliente;
    private String direccionCliente;
    private String telefonoCliente;
    private String emailCliente;

    // Totales
    private BigDecimal subtotal;
    private BigDecimal montoIva5;
    private BigDecimal montoIva10;
    private BigDecimal montoExento;
    private BigDecimal total;

    // Control
    private String estado;
    private String condicionPago;
    private String moneda;
    private String observaciones;
    private String motivoAnulacion;

    // Detalles
    private List<ResponseDetalleFacturaDTO> detalles;

    // Auditoría
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    private String usuarioCreacion;
    private String usuarioActualizacion;
}