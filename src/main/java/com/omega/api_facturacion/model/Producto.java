package com.omega.api_facturacion.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "PRODUCTOS", schema = "FINANCES")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "CODIGO", nullable = false, length = 50)
    private String codigo;

    @Column(name = "NOMBRE", nullable = false, length = 200)
    private String nombre;

    @Column(name = "DESCRIPCION", length = 500)
    private String descripcion;

    @Column(name = "PRECIO_UNITARIO", nullable = false, precision = 18, scale = 2)
    private BigDecimal precioUnitario;

    @Column(name = "STOCK", nullable = false, precision = 10, scale = 2)
    private BigDecimal stock;

    @Column(name = "STOCK_MINIMO", nullable = false, precision = 10, scale = 2)
    private BigDecimal stockMinimo;

    @Column(name = "UNIDAD_MEDIDA", nullable = false, length = 20)
    private String unidadMedida;

    @Column(name = "CATEGORIA", length = 100)
    private String categoria;

    @Column(name = "PORCENTAJE_IVA", nullable = false, precision = 5, scale = 2)
    private BigDecimal porcentajeIva;

    @Column(name = "ESTADO", nullable = false, length = 1)
    private String estado;

    @Column(name = "FECHA_CREACION", nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime fechaCreacion;

    @UpdateTimestamp
    @Column(name = "FECHA_ACTUALIZACION")
    private LocalDateTime fechaActualizacion;

    @Column(name = "USUARIO_CREACION", nullable = false, length = 100, updatable = false)
    private String usuarioCreacion;

    @Column(name = "USUARIO_ACTUALIZACION", length = 100)
    private String usuarioActualizacion;

}