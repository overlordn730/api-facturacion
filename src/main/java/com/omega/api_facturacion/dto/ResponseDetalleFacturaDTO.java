package com.omega.api_facturacion.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ResponseDetalleFacturaDTO {
    private Long id;
    private Long productoId;
    private String codigoProducto;
    private String nombreProducto;
    private BigDecimal cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal porcentajeDescuento;
    private BigDecimal montoDescuento;
    private BigDecimal porcentajeIva;
    private BigDecimal montoIva;
    private BigDecimal subtotal;
    private BigDecimal total;
    private LocalDateTime fechaCreacion;
}