package com.ae.crud.maestro.detalle.service.impl;

import com.ae.crud.maestro.detalle.entity.Factura;
import com.ae.crud.maestro.detalle.entity.FacturaDetalle;
import com.ae.crud.maestro.detalle.repository.FacturaRepository;
import com.ae.crud.maestro.detalle.service.FacturaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class FacturaServiceImpl implements FacturaService {

    private final FacturaRepository facturaRepository;

    private static final Logger LOGGER = LoggerFactory.getLogger(FacturaServiceImpl.class);

    public FacturaServiceImpl(FacturaRepository facturaRepository){
        this.facturaRepository = facturaRepository;
    }

    @Transactional
    public Factura guardar(Factura factura){
        BigDecimal total = BigDecimal.ZERO;
        for (FacturaDetalle facturaDetalle : factura.getDetalles()){
            facturaDetalle.setFactura(factura);

            BigDecimal precioUnitario = facturaDetalle.getPrecioUnitario();
            BigDecimal precioFinal = precioUnitario;
            BigDecimal descuento = facturaDetalle.getDescuento();

            if (descuento != null && descuento.compareTo(BigDecimal.ZERO) > 0){
                precioFinal = precioUnitario.subtract(descuento);
            }

            BigDecimal subTotal = precioFinal
                    .multiply(
                            BigDecimal.valueOf(facturaDetalle.getCantidad())
                    );
            facturaDetalle.setSubTotal(subTotal);
            total = total.add(subTotal);
        }
        factura.setTotal(total);

        return this.facturaRepository.save(factura);
    }

    @Transactional
    public Factura actualizar(Long id, Factura factura){


        factura.getDetalles().forEach(d ->
                LOGGER.info("actualizar() => ID DETALLE RECIBIDO: {}", d.getId())
        );

        Factura facturaDB = facturaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No encontrada"));

        facturaDB.getDetalles().size();

        facturaDB.getDetalles().forEach(d ->
                LOGGER.info("actualizar() => ID DETALLE RECIBIDO: {}", d.getId())
        );

        facturaDB.setCliente(factura.getCliente());
        facturaDB.setNumeroFactura(factura.getNumeroFactura());

        facturaDB.getDetalles().removeIf(detalleDB ->
                factura.getDetalles().stream()
                        .noneMatch(detalleNuevo ->
                                detalleNuevo.getId() != null &&
                                        detalleNuevo.getId().equals(detalleDB.getId())
                        )
        );

        for (FacturaDetalle detalleNuevo : factura.getDetalles()) {

            if (detalleNuevo.getId() == null) {
                // Objeto Nuevo
                detalleNuevo.setFactura(facturaDB);
                facturaDB.getDetalles().add(detalleNuevo);
            } else {
                // Objeto Existente
                FacturaDetalle detalleDB = facturaDB.getDetalles()
                        .stream()
                        .filter(d -> d.getId().equals(detalleNuevo.getId()))
                        .findFirst()
                        .orElseThrow();

                detalleDB.setProducto(detalleNuevo.getProducto());
                detalleDB.setCantidad(detalleNuevo.getCantidad());
                detalleDB.setPrecioUnitario(detalleNuevo.getPrecioUnitario());
                detalleDB.setDescuento(detalleNuevo.getDescuento());
            }
        }

        return facturaDB;
    }

    /*@Transactional
    public Factura actualizar(Long id, Factura factura){
        Factura facObjUpdate = this.obtenerFacturaPorId(id);


        if(factura == null){
            throw new RuntimeException("No Encontrado");
        }

        facObjUpdate.setCliente(factura.getCliente());
        facObjUpdate.setNumeroFactura(factura.getNumeroFactura());

        Map<Long, FacturaDetalle> detallesExistente = facObjUpdate
                .getDetalles()
                .stream()
                .collect(
                        Collectors.toMap(FacturaDetalle::getId, d -> d)
                );

        List<FacturaDetalle> nuevosDetalles = new ArrayList<>();

        for(FacturaDetalle facturaDetalle : factura.getDetalles()){
            if(facturaDetalle.getId() != null && detallesExistente.containsKey(facturaDetalle.getId())){
                FacturaDetalle objetoExistente = detallesExistente.get(facturaDetalle.getId());
                objetoExistente.setProducto(facturaDetalle.getProducto());
                objetoExistente.setCantidad(facturaDetalle.getCantidad());
                objetoExistente.setPrecioUnitario(facturaDetalle.getPrecioUnitario());
                objetoExistente.setDescuento(facturaDetalle.getDescuento());
                nuevosDetalles.add(objetoExistente);
            } else {
                facturaDetalle.setFactura(facObjUpdate);
                nuevosDetalles.add(facturaDetalle);
            }
        }
        facObjUpdate.getDetalles().clear();
        facObjUpdate.getDetalles().addAll(nuevosDetalles);
        return this.facturaRepository.save(facObjUpdate);
    }*/

    @Transactional(
            readOnly = true
    )
    public List<Factura> mostrarTodos(){
        return this.facturaRepository.findAll();
    }

    @Transactional(
            readOnly = true
    )
    public Factura obtenerFacturaPorId(Long id){
        Factura factura = this.facturaRepository.findById(id).orElse(new Factura());
        factura.getDetalles().size();
        return factura;
    }

    public void eliminarFacturaPorId(Long id){
        this.facturaRepository.deleteById(id);
    }
}
