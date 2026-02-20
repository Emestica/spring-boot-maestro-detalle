package com.ae.crud.maestro.detalle.repository;

import com.ae.crud.maestro.detalle.entity.Factura;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FacturaRepository extends JpaRepository<Factura, Long> {
}
