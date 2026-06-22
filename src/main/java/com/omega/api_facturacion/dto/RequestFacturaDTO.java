package com.omega.api_facturacion.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class RequestFacturaDTO {
    private String numeroFactura;
    private String timbrado;
    private LocalDate fechaEmision;
    private LocalDate fechaVencimiento;

    // Datos del cliente
    private String nombreCliente;
    private String rucCiCliente;
    private String direccionCliente;
    private String telefonoCliente;
    private String emailCliente;

    // Control
    private String condicionPago;  // CONTADO o CREDITO, default CONTADO
    private String moneda;         // PYG, USD, etc. default PYG
    private String observaciones;

    // Detalles
    private List<RequestDetalleFacturaDTO> detalles;
}