package com.medicitas.infrastructure.adapter.in.rest;

import com.medicitas.application.usecase.EspecialidadUseCase;
import com.medicitas.domain.model.Especialidad;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/especialidades")
public class EspecialidadRestController {
    private final EspecialidadUseCase especialidades;
    public EspecialidadRestController(EspecialidadUseCase especialidades) { this.especialidades = especialidades; }
    @GetMapping public List<Especialidad> listar() { return especialidades.listar(); }
    @GetMapping("/{id}") public Especialidad obtener(@PathVariable long id) { return especialidades.obtener(id); }
    @PostMapping public ResponseEntity<Especialidad> registrar(@Valid @RequestBody EspecialidadRequest request) {
        Especialidad nueva = especialidades.registrar(request.nombre());
        return ResponseEntity.created(URI.create("/api/especialidades/" + nueva.id())).body(nueva);
    }
    public record EspecialidadRequest(@NotBlank @Size(max=100) String nombre) { }
}
