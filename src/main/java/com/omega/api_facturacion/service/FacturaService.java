package com.omega.api_facturacion.service;

import com.omega.api_facturacion.dto.*;
import com.omega.api_facturacion.model.DetalleFactura;
import com.omega.api_facturacion.model.Factura;
import com.omega.api_facturacion.model.Producto;
import com.omega.api_facturacion.repository.FacturaRepository;
import com.omega.api_facturacion.repository.ProductoRepository;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
public class FacturaService {

    private final FacturaRepository facturaRepository;
    private final ProductoRepository productoRepository;
    private final ModelMapper modelMapper;

    public FacturaService(FacturaRepository facturaRepository,
                          ProductoRepository productoRepository,
                          ModelMapper modelMapper) {
        this.facturaRepository = facturaRepository;
        this.productoRepository = productoRepository;
        this.modelMapper = modelMapper;
    }

    // ─── CREAR FACTURA ────────────────────────────────────────────────────────────
    @Transactional
    public ResponseFacturaDTO crearFactura(RequestFacturaDTO requestDTO) {

        // Validar número de factura + timbrado únicos
        if (facturaRepository.findByNumeroFacturaAndTimbrado(
                requestDTO.getNumeroFactura(), requestDTO.getTimbrado()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una factura con número: " + requestDTO.getNumeroFactura()
                            + " y timbrado: " + requestDTO.getTimbrado()
            );
        }

        if (requestDTO.getDetalles() == null || requestDTO.getDetalles().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La factura debe tener al menos un detalle"
            );
        }

        // Construir la entidad Factura
        Factura factura = new Factura();
        factura.setNumeroFactura(requestDTO.getNumeroFactura());
        factura.setTimbrado(requestDTO.getTimbrado());
        factura.setFechaEmision(requestDTO.getFechaEmision() != null
                ? requestDTO.getFechaEmision() : LocalDate.now());
        factura.setFechaVencimiento(requestDTO.getFechaVencimiento());
        factura.setNombreCliente(requestDTO.getNombreCliente());
        factura.setRucCiCliente(requestDTO.getRucCiCliente());
        factura.setDireccionCliente(requestDTO.getDireccionCliente());
        factura.setTelefonoCliente(requestDTO.getTelefonoCliente());
        factura.setEmailCliente(requestDTO.getEmailCliente());
        factura.setCondicionPago(requestDTO.getCondicionPago() != null
                ? requestDTO.getCondicionPago() : "CONTADO");
        factura.setMoneda(requestDTO.getMoneda() != null
                ? requestDTO.getMoneda() : "PYG");
        factura.setObservaciones(requestDTO.getObservaciones());
        factura.setEstado("PENDIENTE");
        factura.setUsuarioCreacion("SISTEMA");

        // Acumuladores de totales
        BigDecimal subtotalFactura  = BigDecimal.ZERO;
        BigDecimal montoIva5        = BigDecimal.ZERO;
        BigDecimal montoIva10       = BigDecimal.ZERO;
        BigDecimal montoExento      = BigDecimal.ZERO;

        // Procesar cada detalle
        for (RequestDetalleFacturaDTO detalleDTO : requestDTO.getDetalles()) {

            Producto producto = productoRepository.findById(detalleDTO.getProductoId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Producto no encontrado con ID: " + detalleDTO.getProductoId()
                    ));

            if (!"A".equals(producto.getEstado())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El producto '" + producto.getNombre() + "' no está activo"
                );
            }

            BigDecimal cantidad           = detalleDTO.getCantidad();
            BigDecimal porcDescuento      = detalleDTO.getPorcentajeDescuento() != null
                    ? detalleDTO.getPorcentajeDescuento() : BigDecimal.ZERO;
            BigDecimal precioUnitario     = producto.getPrecioUnitario();
            BigDecimal porcentajeIva      = producto.getPorcentajeIva();

            // Cálculos
            BigDecimal montoDescuento = precioUnitario
                    .multiply(cantidad)
                    .multiply(porcDescuento)
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

            BigDecimal subtotalDetalle = precioUnitario
                    .multiply(cantidad)
                    .subtract(montoDescuento)
                    .setScale(2, RoundingMode.HALF_UP);

            BigDecimal montoIvaDetalle = subtotalDetalle
                    .multiply(porcentajeIva)
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

            BigDecimal totalDetalle = subtotalDetalle.add(montoIvaDetalle);

            // Construir el detalle
            DetalleFactura detalle = new DetalleFactura();
            detalle.setFactura(factura);
            detalle.setProducto(producto);
            detalle.setCodigoProducto(producto.getCodigo());
            detalle.setNombreProducto(producto.getNombre());
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(precioUnitario);
            detalle.setPorcentajeDescuento(porcDescuento);
            detalle.setMontoDescuento(montoDescuento);
            detalle.setPorcentajeIva(porcentajeIva);
            detalle.setMontoIva(montoIvaDetalle);
            detalle.setSubtotal(subtotalDetalle);
            detalle.setTotal(totalDetalle);
            detalle.setUsuarioCreacion("SISTEMA");

            factura.getDetalles().add(detalle);

            // Acumular en los totales de la factura
            subtotalFactura = subtotalFactura.add(subtotalDetalle);

            int ivaPorcentaje = porcentajeIva.intValue();
            switch (ivaPorcentaje) {
                case 5  -> montoIva5   = montoIva5.add(montoIvaDetalle);
                case 10 -> montoIva10  = montoIva10.add(montoIvaDetalle);
                case 0  -> montoExento = montoExento.add(subtotalDetalle);
            }
        }

        // Setear totales en la factura
        factura.setSubtotal(subtotalFactura);
        factura.setMontoIva5(montoIva5);
        factura.setMontoIva10(montoIva10);
        factura.setMontoExento(montoExento);
        factura.setTotal(subtotalFactura.add(montoIva5).add(montoIva10));

        Factura facturaGuardada = facturaRepository.save(factura);
        return mapToResponseDTO(facturaGuardada);
    }

    // ─── OBTENER TODAS ────────────────────────────────────────────────────────────
    public List<ResponseFacturaDTO> obtenerFacturas(String estado) {
        List<Factura> facturas = (estado == null || estado.equalsIgnoreCase("TODOS"))
                ? facturaRepository.findAll()
                : facturaRepository.findByEstado(estado.toUpperCase());

        return facturas.stream().map(this::mapToResponseDTO).toList();
    }

    // ─── OBTENER POR ID ───────────────────────────────────────────────────────────
    public ResponseFacturaDTO obtenerPorId(Long id) {
        return facturaRepository.findById(id)
                .map(this::mapToResponseDTO)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Factura no encontrada con ID: " + id
                ));
    }

    // ─── ANULAR FACTURA ───────────────────────────────────────────────────────────
    @Transactional
    public ResponseFacturaDTO anularFactura(Long id, String motivo) {
        Factura factura = facturaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Factura no encontrada con ID: " + id
                ));

        if ("ANULADA".equals(factura.getEstado())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La factura ya se encuentra anulada"
            );
        }

        factura.setEstado("ANULADA");
        factura.setMotivoAnulacion(motivo);
        factura.setUsuarioActualizacion("SISTEMA");

        return mapToResponseDTO(facturaRepository.save(factura));
    }

    // ─── MAPPER MANUAL (Factura → ResponseFacturaDTO) ─────────────────────────────
    // ModelMapper puede tener problemas con relaciones lazy de JPA,
    // por eso se mapea manualmente para tener control total
    private ResponseFacturaDTO mapToResponseDTO(Factura factura) {
        ResponseFacturaDTO dto = modelMapper.map(factura, ResponseFacturaDTO.class);
        dto.setDetalles(
                factura.getDetalles().stream()
                        .map(d -> modelMapper.map(d, ResponseDetalleFacturaDTO.class))
                        .toList()
        );
        return dto;
    }
}