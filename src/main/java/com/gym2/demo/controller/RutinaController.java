package com.gym2.demo.controller;
import com.gym2.demo.DTO.RutinaDTO;
import com.gym2.demo.DTO.RutinaResponse;
import com.gym2.demo.service.RutinaService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rutinas")
public class RutinaController {

    private final RutinaService rutinaService;

    public RutinaController(RutinaService rutinaService) {
        this.rutinaService = rutinaService;
    }

    // Crear rutina para el usuario autenticado
    @PostMapping
    public ResponseEntity<RutinaResponse> crearRutina(@RequestBody RutinaDTO dto, Authentication authentication) {
        String username = authentication.getName();
        RutinaResponse created = rutinaService.crearRutina(dto, username);
        return ResponseEntity.ok(created);
    }

    // Listar rutinas del usuario autenticado
    @GetMapping
    public ResponseEntity<List<RutinaResponse>> listar(Authentication authentication) {
        String username = authentication.getName();
        return ResponseEntity.ok(rutinaService.listarRutinasUsuario(username));
    }

    // Obtener una rutina por id (solo si pertenece al usuario)
    @GetMapping("/{id}")
    public ResponseEntity<RutinaResponse> obtener(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        RutinaResponse r = rutinaService.getRutinaByIdForUser(id, username);
        return ResponseEntity.ok(r);
    }

    // Actualizar rutina
    @PutMapping("/{id}")
    public ResponseEntity<RutinaResponse> actualizar(@PathVariable Long id, @RequestBody RutinaDTO dto, Authentication authentication) {
        String username = authentication.getName();
        RutinaResponse updated = rutinaService.updateRutina(id, dto, username);
        return ResponseEntity.ok(updated);
    }

    // Borrar rutina
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> borrar(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        rutinaService.deleteRutina(id, username);
        return ResponseEntity.noContent().build();
    }
}
