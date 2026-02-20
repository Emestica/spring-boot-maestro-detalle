package com.ae.crud.maestro.detalle.service;

import com.ae.crud.maestro.detalle.entity.Factura;

import java.util.List;

public interface FacturaService {

    public Factura guardar(Factura factura);

    public List<Factura> mostrarTodos();

    public Factura obtenerFacturaPorId(Long id);

    public void eliminarFacturaPorId(Long id);

    public Factura actualizar(Long id, Factura factura);
}
