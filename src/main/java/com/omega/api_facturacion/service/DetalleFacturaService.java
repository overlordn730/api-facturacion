package com.omega.api_facturacion.service;

import com.omega.api_facturacion.dto.ResponseDetalleFacturaDTO;
import com.omega.api_facturacion.repository.DetalleFacturaRepository;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class DetalleFacturaService {

    private final DetalleFacturaRepository detalleFacturaRepository;
    private final ModelMapper modelMapper;

    public DetalleFacturaService(DetalleFacturaRepository detalleFacturaRepository,
                                 ModelMapper modelMapper) {
        this.detalleFacturaRepository = detalleFacturaRepository;
        this.modelMapper = modelMapper;
    }

    public List<ResponseDetalleFacturaDTO> obtenerPorFacturaId(Long facturaId) {
        return detalleFacturaRepository.findByFacturaId(facturaId)
                .stream()
                .map(detalle -> modelMapper.map(detalle, ResponseDetalleFacturaDTO.class))
                .toList();
    }

    public ResponseDetalleFacturaDTO obtenerPorId(Long id) {
        return detalleFacturaRepository.findById(id)
                .map(detalle -> modelMapper.map(detalle, ResponseDetalleFacturaDTO.class))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Detalle no encontrado con ID: " + id
                ));
    }
}