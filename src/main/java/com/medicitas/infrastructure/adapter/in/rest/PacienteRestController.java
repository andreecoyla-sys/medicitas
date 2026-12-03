package com.medicitas.infrastructure.adapter.in.rest;

import com.medicitas.application.usecase.PacienteUseCase;
import com.medicitas.domain.model.Paciente;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/pacientes")
public class PacienteRestController {
    private final PacienteUseCase pacientes;
    public PacienteRestController(PacienteUseCase pacientes) { this.pacientes = pacientes; }
    @GetMapping public List<Paciente> listar(@RequestParam(required=false) String busqueda) { return pacientes.listar(busqueda); }
    @GetMapping("/{id}") public Paciente obtener(@PathVariable long id) { return pacientes.obtener(id); }
    @PostMapping public ResponseEntity<Paciente> registrar(@Valid @RequestBody PacienteRequest request) {
        Paciente nuevo = pacientes.registrar(request.nombre(), request.dni(), request.telefono(), request.correo());
        return ResponseEntity.created(URI.create("/api/pacientes/" + nuevo.id())).body(nuevo);
    }
    public record PacienteRequest(@NotBlank @Size(max=100) String nombre, @NotBlank @Pattern(regexp="\\d{8}", message="El DNI debe tener exactamente 8 dígitos") String dni, @Size(max=15) String telefono, @Email @Size(max=100) String correo) { }
}
