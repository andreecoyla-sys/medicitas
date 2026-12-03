package com.medicitas.infrastructure.adapter.in.rest;

import com.medicitas.application.usecase.MedicoUseCase;
import com.medicitas.domain.model.Medico;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/medicos")
public class MedicoRestController {
    private final MedicoUseCase medicos;
    public MedicoRestController(MedicoUseCase medicos) { this.medicos = medicos; }
    @GetMapping public List<Medico> listar() { return medicos.listar(); }
    @GetMapping("/{id}") public Medico obtener(@PathVariable long id) { return medicos.obtener(id); }
    @PostMapping public ResponseEntity<Medico> registrar(@Valid @RequestBody MedicoRequest request) {
        Medico nuevo = medicos.registrar(request.nombre(), request.especialidadId(), request.horaInicio(), request.horaFin());
        return ResponseEntity.created(URI.create("/api/medicos/" + nuevo.id())).body(nuevo);
    }
    public record MedicoRequest(@NotBlank @Size(max=100) String nombre, @Positive long especialidadId, @NotNull LocalTime horaInicio, @NotNull LocalTime horaFin) { }
}
