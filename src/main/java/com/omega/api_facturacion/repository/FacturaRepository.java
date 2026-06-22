package com.omega.api_facturacion.repository;

import com.omega.api_facturacion.model.Factura;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface FacturaRepository extends JpaRepository<Factura, Long> {
    Optional<Factura> findByNumeroFacturaAndTimbrado(String numeroFactura, String timbrado);
    List<Factura> findByEstado(String estado);
    List<Factura> findByRucCiCliente(String rucCiCliente);
    List<Factura> findByFechaEmisionBetween(LocalDate desde, LocalDate hasta);
}