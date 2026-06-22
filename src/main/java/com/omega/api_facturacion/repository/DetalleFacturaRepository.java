package com.omega.api_facturacion.repository;

import com.omega.api_facturacion.model.DetalleFactura;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DetalleFacturaRepository extends JpaRepository<DetalleFactura, Long> {
    List<DetalleFactura> findByFacturaId(Long facturaId);
    boolean existsByProductoId(Long productoId);
}