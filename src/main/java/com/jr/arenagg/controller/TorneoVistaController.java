package com.jr.arenagg.controller;

import com.jr.arenagg.model.Torneo;
import com.jr.arenagg.service.TorneoService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/torneos")
public class TorneoVistaController {

    private TorneoService torneoService;

    public TorneoVistaController(TorneoService torneoService){
        this.torneoService = torneoService;
    }

    //LISTA
    @GetMapping
    public String lista(Model model){
        model.addAttribute("torneos", torneoService.traerTodos());
        return "torneos/lista";
    }

    //FORMULARIO VACÍO
    @GetMapping("/nuevo")
    public String nuevo(Model model){
        model.addAttribute("torneo", new Torneo());
        return "torneos/formulario";
    }

    //FORMULARIO CON DATOS
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable int id, Model model){
        return torneoService.traerUno(id)
                .map(torneo -> {
                    model.addAttribute("torneo", torneo);
                    return "torneos/formulario";
                })
                .orElse("redirect:/torneos");
    }

    //GUARDAR (crear o actualizar)
    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Torneo torneo){
        torneoService.guardar(torneo);
        return "redirect:/torneos";
    }

    //ELIMINAR
    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable int id, RedirectAttributes redirect){
        try {
            torneoService.eliminar(id);
        } catch (DataIntegrityViolationException e) {
            redirect.addFlashAttribute("error", "No se puede eliminar el torneo: tiene partidas asociadas.");
        }
        return "redirect:/torneos";
    }
}
