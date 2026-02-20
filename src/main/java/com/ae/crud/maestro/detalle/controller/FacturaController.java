package com.ae.crud.maestro.detalle.controller;

import com.ae.crud.maestro.detalle.entity.Factura;
import com.ae.crud.maestro.detalle.entity.FacturaDetalle;
import com.ae.crud.maestro.detalle.service.FacturaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/facturas")
public class FacturaController {

    private final FacturaService facturaService;

    public FacturaController(FacturaService facturaService){
        this.facturaService = facturaService;
    }

    @GetMapping
    public String listar(Model model){
        model.addAttribute("listaFacturas", facturaService.mostrarTodos());
        return "factura/lista";
    }

    @GetMapping("/nuevo")
    public String mostrarFormulario(Model model){
        Factura factura = new Factura();
        factura.getDetalles().add(new FacturaDetalle());
        model.addAttribute("objFactura", factura);
        return  "factura/formulario";
    }

    @PostMapping
    public String guardar(@ModelAttribute Factura factura, RedirectAttributes redirectAttributes){
        if(factura.getId() != null){
            facturaService.actualizar(factura.getId(), factura);
            redirectAttributes.addFlashAttribute("mensajeExito","Factura actualizada correctamente.");
        } else {
            facturaService.guardar(factura);
            redirectAttributes.addFlashAttribute("mensajeExito","Factura creada correctamente.");
        }
        return "redirect:/facturas";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id){
        facturaService.eliminarFacturaPorId(id);
        return "redirect:/facturas";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model){
        model.addAttribute("objFactura", this.facturaService.obtenerFacturaPorId(id));
        return "factura/formulario";
    }
}