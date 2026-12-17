package com.jr.arenagg.controller;

import com.jr.arenagg.model.Equipo;
import com.jr.arenagg.model.Patrocinador;
import com.jr.arenagg.service.EquipoService;
import com.jr.arenagg.service.PatrocinadorService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/patrocinadores")
public class PatrocinadorVistaController {

    private PatrocinadorService patrocinadorService;
    private EquipoService equipoService;

    public PatrocinadorVistaController(PatrocinadorService patrocinadorService,
                                       EquipoService equipoService){
        this.patrocinadorService = patrocinadorService;
        this.equipoService = equipoService;
    }

    //LISTA
    @GetMapping
    public String lista(Model model){
        model.addAttribute("patrocinadores", patrocinadorService.traerTodos());
        return "patrocinadores/lista";
    }

    //FORMULARIO VACÍO
    @GetMapping("/nuevo")
    public String nuevo(Model model){
        model.addAttribute("patrocinador", new Patrocinador());
        model.addAttribute("equipos", equipoService.traerTodos());
        model.addAttribute("equiposSeleccionados", Set.of());
        return "patrocinadores/formulario";
    }

    //FORMULARIO CON DATOS
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable int id, Model model){
        return patrocinadorService.traerUno(id)
                .map(patrocinador -> {
                    model.addAttribute("patrocinador", patrocinador);
                    model.addAttribute("equipos", equipoService.traerTodos());
                    // ids de los equipos que ya apoya, para marcarlos en el select múltiple
                    model.addAttribute("equiposSeleccionados",
                            patrocinador.getEquipos().stream().map(Equipo::getId).collect(Collectors.toSet()));
                    return "patrocinadores/formulario";
                })
                .orElse("redirect:/patrocinadores");
    }

    //GUARDAR (crear o actualizar)
    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Patrocinador patrocinador,
                          @RequestParam(required = false) List<Integer> equipoIds){

        // Equipos elegidos en el select múltiple (si no se elige ninguno, la lista queda vacía)
        List<Equipo> equipos = new ArrayList<>();
        if (equipoIds != null) {
            for (Integer equipoId : equipoIds) {
                equipoService.traerUno(equipoId).ifPresent(equipos::add);
            }
        }
        patrocinador.setEquipos(equipos);

        patrocinadorService.guardar(patrocinador);
        return "redirect:/patrocinadores";
    }

    //ELIMINAR
    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable int id){
        patrocinadorService.eliminar(id);
        return "redirect:/patrocinadores";
    }
}
