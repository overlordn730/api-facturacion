package com.omega.api_facturacion.controller;

import com.omega.api_facturacion.dto.RequestFacturaDTO;
import com.omega.api_facturacion.dto.ResponseFacturaDTO;
import com.omega.api_facturacion.service.FacturaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/facturas")
public class FacturaController {

    private static final Logger log = LoggerFactory.getLogger(FacturaController.class);

    private final FacturaService facturaService;

    public FacturaController(FacturaService facturaService) {
        this.facturaService = facturaService;
    }

    // POST /api/v1/facturas
    @PostMapping
    public ResponseEntity<ResponseFacturaDTO> crearFactura(@RequestBody RequestFacturaDTO requestDTO) {
        log.info("Solicitud de creación de factura: número={}, timbrado={}, cliente={}",
                requestDTO.getNumeroFactura(),
                requestDTO.getTimbrado(),
                requestDTO.getRucCiCliente());

        ResponseFacturaDTO response = facturaService.crearFactura(requestDTO);

        log.info("Factura creada exitosamente: ID={}, total={}",
                response.getId(), response.getTotal());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET /api/v1/facturas?estado=PENDIENTE | PAGADA | ANULADA | TODOS
    @GetMapping
    public ResponseEntity<List<ResponseFacturaDTO>> obtenerFacturas(
            @RequestParam(required = false, defaultValue = "TODOS") String estado) {
        log.info("Consulta de facturas con filtro estado={}", estado);
        return ResponseEntity.ok(facturaService.obtenerFacturas(estado));
    }

    // GET /api/v1/facturas/{id}
    @GetMapping("/{id}")
    public ResponseEntity<ResponseFacturaDTO> obtenerPorId(@PathVariable Long id) {
        log.info("Consulta de factura por ID={}", id);
        return ResponseEntity.ok(facturaService.obtenerPorId(id));
    }

    // PATCH /api/v1/facturas/{id}/anular
    // Body: { "motivo": "Error en datos del cliente" }
    @PatchMapping("/{id}/anular")
    public ResponseEntity<ResponseFacturaDTO> anularFactura(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        String motivo = body.getOrDefault("motivo", "Sin motivo especificado");
        log.warn("Solicitud de anulación de factura ID={}, motivo={}", id, motivo);

        ResponseFacturaDTO response = facturaService.anularFactura(id, motivo);

        log.warn("Factura ID={} anulada exitosamente", id);
        return ResponseEntity.ok(response);
    }
}