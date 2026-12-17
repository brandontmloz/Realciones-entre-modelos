package com.jr.arenagg.controller;

import com.jr.arenagg.model.Entrenador;
import com.jr.arenagg.model.Equipo;
import com.jr.arenagg.service.EntrenadorService;
import com.jr.arenagg.service.EquipoService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/equipos")
public class EquipoVistaController {

    private EquipoService equipoService;
    private EntrenadorService entrenadorService;

    public EquipoVistaController(EquipoService equipoService, EntrenadorService entrenadorService){
        this.equipoService = equipoService;
        this.entrenadorService = entrenadorService;
    }

    //LISTA
    @GetMapping
    public String lista(Model model){
        model.addAttribute("equipos", equipoService.traerTodos());
        return "equipos/lista";
    }

    //FORMULARIO VACÍO
    @GetMapping("/nuevo")
    public String nuevo(Model model){
        model.addAttribute("equipo", new Equipo());
        model.addAttribute("entrenadores", entrenadorService.traerTodos());
        return "equipos/formulario";
    }

    //FORMULARIO CON DATOS
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable int id, Model model){
        return equipoService.traerUno(id)
                .map(equipo -> {
                    model.addAttribute("equipo", equipo);
                    model.addAttribute("entrenadores", entrenadorService.traerTodos());
                    return "equipos/formulario";
                })
                .orElse("redirect:/equipos");
    }

    //GUARDAR (crear o actualizar)
    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Equipo equipo,
                          @RequestParam(required = false) Integer entrenadorId,
                          Model model){

        // Entrenador elegido en el <select> (vacío = sin entrenador)
        Entrenador entrenador = null;
        if (entrenadorId != null) {
            entrenador = entrenadorService.traerUno(entrenadorId).orElse(null);
        }
        equipo.setEntrenador(entrenador);

        // Un entrenador dirige un solo equipo
        if (entrenador != null && equipoService.entrenadorOcupado(entrenador.getId(), equipo.getId())) {
            return volverConError(equipo, model,
                    "El entrenador " + entrenador.getNombre() + " ya dirige otro equipo.");
        }

        try {
            equipoService.guardar(equipo);
        } catch (DataIntegrityViolationException e) {
            // Respaldo: la restricción UNIQUE de la base de datos también lo impide
            return volverConError(equipo, model, "No se pudo guardar: el entrenador ya está asignado a otro equipo.");
        }
        return "redirect:/equipos";
    }

    //ELIMINAR
    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable int id, RedirectAttributes redirect){
        try {
            equipoService.eliminar(id);
        } catch (DataIntegrityViolationException e) {
            redirect.addFlashAttribute("error",
                    "No se puede eliminar el equipo: tiene jugadores, partidas o patrocinadores asociados.");
        }
        return "redirect:/equipos";
    }

    private String volverConError(Equipo equipo, Model model, String mensaje){
        model.addAttribute("equipo", equipo);
        model.addAttribute("entrenadores", entrenadorService.traerTodos());
        model.addAttribute("error", mensaje);
        return "equipos/formulario";
    }
}
