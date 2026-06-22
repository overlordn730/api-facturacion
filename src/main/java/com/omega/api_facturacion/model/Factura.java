package com.omega.api_facturacion.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "FACTURAS", schema = "FINANCES")
@Getter
@Setter
@NoArgsConstructor
public class Factura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "NUMERO_FACTURA", nullable = false, length = 20)
    private String numeroFactura;

    @Column(name = "TIMBRADO", nullable = false, length = 20)
    private String timbrado;

    @Column(name = "FECHA_EMISION", nullable = false)
    private LocalDate fechaEmision;

    @Column(name = "FECHA_VENCIMIENTO")
    private LocalDate fechaVencimiento;

    // ─── Datos del cliente (snapshot) ───
    @Column(name = "NOMBRE_CLIENTE", nullable = false, length = 300)
    private String nombreCliente;

    @Column(name = "RUC_CI_CLIENTE", nullable = false, length = 20)
    private String rucCiCliente;

    @Column(name = "DIRECCION_CLIENTE", length = 500)
    private String direccionCliente;

    @Column(name = "TELEFONO_CLIENTE", length = 30)
    private String telefonoCliente;

    @Column(name = "EMAIL_CLIENTE", length = 150)
    private String emailCliente;

    // ─── Totales ───
    @Column(name = "SUBTOTAL", nullable = false, precision = 18, scale = 2)
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(name = "MONTO_IVA5", nullable = false, precision = 18, scale = 2)
    private BigDecimal montoIva5 = BigDecimal.ZERO;

    @Column(name = "MONTO_IVA10", nullable = false, precision = 18, scale = 2)
    private BigDecimal montoIva10 = BigDecimal.ZERO;

    @Column(name = "MONTO_EXENTO", nullable = false, precision = 18, scale = 2)
    private BigDecimal montoExento = BigDecimal.ZERO;

    @Column(name = "TOTAL", nullable = false, precision = 18, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    // ─── Control ───
    @Column(name = "ESTADO", nullable = false, length = 20)
    private String estado = "PENDIENTE";

    @Column(name = "MOTIVO_ANULACION", length = 500)
    private String motivoAnulacion;

    @Column(name = "OBSERVACIONES", length = 1000)
    private String observaciones;

    @Column(name = "CONDICION_PAGO", nullable = false, length = 20)
    private String condicionPago = "CONTADO";

    @Column(name = "MONEDA", nullable = false, length = 10)
    private String moneda = "PYG";

    // ─── Auditoría ───
    @CreationTimestamp
    @Column(name = "FECHA_CREACION", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @UpdateTimestamp
    @Column(name = "FECHA_ACTUALIZACION")
    private LocalDateTime fechaActualizacion;

    @Column(name = "USUARIO_CREACION", nullable = false, length = 100, updatable = false)
    private String usuarioCreacion;

    @Column(name = "USUARIO_ACTUALIZACION", length = 100)
    private String usuarioActualizacion;

    // ─── Relación con DetalleFactura ───
    @OneToMany(
            mappedBy = "factura",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private List<DetalleFactura> detalles = new ArrayList<>();
}