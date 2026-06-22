package com.omega.api_facturacion.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "DETALLE_FACTURAS", schema = "FINANCES")
@Getter
@Setter
@NoArgsConstructor
public class DetalleFactura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    // ─── Relación con Factura ───
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "FACTURA_ID", nullable = false)
    @JsonIgnore
    private Factura factura;

    // ─── Relación con Producto ───
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PRODUCTO_ID", nullable = false)
    private Producto producto;

    // ─── Snapshot del producto al momento de facturar ───
    @Column(name = "CODIGO_PRODUCTO", nullable = false, length = 50)
    private String codigoProducto;

    @Column(name = "NOMBRE_PRODUCTO", nullable = false, length = 200)
    private String nombreProducto;

    // ─── Cantidades y precios ───
    @Column(name = "CANTIDAD", nullable = false, precision = 10, scale = 2)
    private BigDecimal cantidad;

    @Column(name = "PRECIO_UNITARIO", nullable = false, precision = 18, scale = 2)
    private BigDecimal precioUnitario;

    @Column(name = "PORCENTAJE_DESCUENTO", nullable = false, precision = 5, scale = 2)
    private BigDecimal porcentajeDescuento = BigDecimal.ZERO;

    @Column(name = "MONTO_DESCUENTO", nullable = false, precision = 18, scale = 2)
    private BigDecimal montoDescuento = BigDecimal.ZERO;

    @Column(name = "PORCENTAJE_IVA", nullable = false, precision = 5, scale = 2)
    private BigDecimal porcentajeIva;

    @Column(name = "MONTO_IVA", nullable = false, precision = 18, scale = 2)
    private BigDecimal montoIva = BigDecimal.ZERO;

    @Column(name = "SUBTOTAL", nullable = false, precision = 18, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "TOTAL", nullable = false, precision = 18, scale = 2)
    private BigDecimal total;

    // ─── Auditoría ───
    @CreationTimestamp
    @Column(name = "FECHA_CREACION", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "USUARIO_CREACION", nullable = false, length = 100, updatable = false)
    private String usuarioCreacion;
}