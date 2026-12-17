package com.jr.arenagg.controller;

import com.jr.arenagg.model.Jugador;
import com.jr.arenagg.service.EquipoService;
import com.jr.arenagg.service.JugadorService;
import com.jr.arenagg.service.PerfilGamerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/jugadores")
public class JugadorVistaController {
    private  JugadorService jugadorService;
    private EquipoService equipoService;
    private PerfilGamerService perfilGamerService;

    public JugadorVistaController(
            JugadorService jugadorService,
            EquipoService equipoService,
            PerfilGamerService perfilGamerService){

        this.jugadorService = jugadorService;
        this.equipoService = equipoService;
        this.perfilGamerService = perfilGamerService;
    }

    //LISTA
    @GetMapping
    public String lista(Model model){
        model.addAttribute("jugadores", jugadorService.traerTodos());
        return "jugadores/lista";
    }

    //FORMULARIO VACÍO
    @GetMapping("/nuevo")
    public String nuevo(Model model){
        model.addAttribute("jugador", new Jugador());
        cargarListas(model);
        return "jugadores/formulario";
    }

    //FORMULARIO CON DATOS
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable int id, Model model){
        return jugadorService.traerUno(id)
                .map(jugador -> {
                    model.addAttribute("jugador", jugador);
                    cargarListas(model);
                    return "jugadores/formulario";
                })
                .orElse("redirect:/jugadores");
    }

    //GUARDAR (crear o actualizar)
    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Jugador jugador,
                          @RequestParam(required = false) Integer equipoId,
                          @RequestParam(required = false) Integer perfilId){

        // El <select> envía solo el id; aquí se busca la entidad (vacío = sin equipo / sin perfil)
        jugador.setEquipo(equipoId == null ? null : equipoService.traerUno(equipoId).orElse(null));
        jugador.setPerfil(perfilId == null ? null : perfilGamerService.traerUno(perfilId).orElse(null));

        jugadorService.guardar(jugador);
        return "redirect:/jugadores";
    }

    //ELIMINAR
    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable int id){
        jugadorService.eliminar(id);
        return "redirect:/jugadores";
    }

    private void cargarListas(Model model){
        // Los nombres deben coincidir con los de la plantilla: equipos y perfiles
        model.addAttribute("equipos", equipoService.traerTodos());
        model.addAttribute("perfiles", perfilGamerService.traerTodos());
    }
}
