package com.medicitas.infrastructure.adapter.in.rest;

import com.medicitas.application.usecase.CitaUseCase;
import com.medicitas.domain.model.Cita;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/citas")
public class CitaRestController {
    private final CitaUseCase citas;
    public CitaRestController(CitaUseCase citas) { this.citas = citas; }
    @GetMapping public List<Cita> listar(@RequestParam(required=false) String estado) { return citas.listar(estado); }
    @PostMapping public ResponseEntity<Cita> registrar(@Valid @RequestBody CitaRequest request) {
        Cita nueva = citas.registrar(request.pacienteId(), request.medicoId(), request.fecha(), request.hora());
        return ResponseEntity.created(URI.create("/api/citas/" + nueva.id())).body(nueva);
    }
    @GetMapping("/paciente/{id}") public List<Cita> porPaciente(@PathVariable long id) { return citas.porPaciente(id); }
    @GetMapping("/medico/{id}") public List<Cita> porMedico(@PathVariable long id) { return citas.porMedico(id); }
    @GetMapping("/disponibilidad") public List<LocalTime> disponibilidad(@RequestParam long medicoId, @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate fecha) { return citas.disponibilidad(medicoId, fecha); }
    @PatchMapping("/{id}/cancelar") public Cita cancelar(@PathVariable long id) { return citas.cancelar(id); }
    @PatchMapping("/{id}/atender") public Cita atender(@PathVariable long id) { return citas.atender(id); }
    public record CitaRequest(@Positive long pacienteId, @Positive long medicoId, @NotNull LocalDate fecha, @NotNull LocalTime hora) { }
}
