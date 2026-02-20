package com.ae.crud.maestro.detalle;

import com.ae.crud.maestro.detalle.entity.Factura;
import com.ae.crud.maestro.detalle.entity.FacturaDetalle;
import com.ae.crud.maestro.detalle.service.FacturaService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;

@SpringBootApplication
public class CrudMaestroDetalleApplication {

	public static void main(String[] args) {
		SpringApplication.run(CrudMaestroDetalleApplication.class, args);
	}

	@Bean
	CommandLineRunner test(FacturaService facturaService){
		return args -> {
			Factura factura = new Factura();

			factura.setNumeroFactura("20SD0003");
			factura.setCliente("Cliente desde Command Line Runner");

			FacturaDetalle facturaDetalle1 = new FacturaDetalle();
			facturaDetalle1.setProducto("Mouse Maxell");
			facturaDetalle1.setCantidad(2);
			facturaDetalle1.setPrecioUnitario(new BigDecimal("10.99"));
			facturaDetalle1.setDescuento(BigDecimal.ZERO);

			FacturaDetalle facturaDetalle2 = new FacturaDetalle();
			facturaDetalle2.setProducto("USB 8 GB KINGSTONE");
			facturaDetalle2.setCantidad(2);
			facturaDetalle2.setPrecioUnitario(new BigDecimal("8.99"));
			facturaDetalle2.setDescuento(new BigDecimal("3.99"));

			factura.addDetalle(facturaDetalle1);
			factura.addDetalle(facturaDetalle2);

			facturaService.guardar(factura);
		};
	}
}