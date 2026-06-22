package com.omega.api_facturacion.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class RequestDetalleFacturaDTO {
    private Long productoId;
    private BigDecimal cantidad;
    private BigDecimal porcentajeDescuento; // opcional, default 0
}