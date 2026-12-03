package com.medicitas.application.usecase;

import com.medicitas.domain.model.Cita;
import com.medicitas.domain.model.Medico;
import com.medicitas.domain.port.CitaRepositoryPort;
import com.medicitas.domain.port.MedicoRepositoryPort;
import com.medicitas.domain.port.PacienteRepositoryPort;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class CitaUseCase {
    private final CitaRepositoryPort citas;
    private final PacienteRepositoryPort pacientes;
    private final MedicoRepositoryPort medicos;
    private final Clock clock;
    public CitaUseCase(CitaRepositoryPort citas, PacienteRepositoryPort pacientes, MedicoRepositoryPort medicos, Clock clock) {
        this.citas = citas; this.pacientes = pacientes; this.medicos = medicos; this.clock = clock;
    }
    public List<Cita> listar(String estado) { return citas.findAll(estado); }
    public List<Cita> porPaciente(long id) { if (pacientes.findById(id).isEmpty()) throw new RecursoNoEncontradoException("No se encontró el paciente."); return citas.findByPaciente(id); }
    public List<Cita> porMedico(long id) { if (medicos.findById(id).isEmpty()) throw new RecursoNoEncontradoException("No se encontró el médico."); return citas.findByMedico(id); }
    public List<LocalTime> disponibilidad(long medicoId, LocalDate fecha) {
        Medico medico = medicos.findById(medicoId).orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el médico."));
        validarFecha(fecha);
        List<LocalTime> ocupadas = citas.findHorasOcupadas(medicoId, fecha);
        List<LocalTime> disponibles = new ArrayList<>();
        for (LocalTime hora = medico.horaInicio(); !hora.plusMinutes(30).isAfter(medico.horaFin()); hora = hora.plusMinutes(30)) {
            if ((fecha.isAfter(LocalDate.now(clock)) || hora.isAfter(LocalTime.now(clock))) && !ocupadas.contains(hora)) disponibles.add(hora);
        }
        return disponibles;
    }
    public Cita registrar(long pacienteId, long medicoId, LocalDate fecha, LocalTime hora) {
        var paciente = pacientes.findById(pacienteId).orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el paciente."));
        Medico medico = medicos.findById(medicoId).orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el médico."));
        validarFecha(fecha);
        if (hora == null) throw new ReglaNegocioException("Selecciona una hora disponible.");
        if (fecha.equals(LocalDate.now(clock)) && !hora.isAfter(LocalTime.now(clock))) throw new ReglaNegocioException("No puedes reservar una hora que ya pasó.");
        long minutosDesdeInicio = Duration.between(medico.horaInicio(), hora).toMinutes();
        if (minutosDesdeInicio < 0 || minutosDesdeInicio % 30 != 0 || hora.plusMinutes(30).isAfter(medico.horaFin()))
            throw new ReglaNegocioException("La cita debe estar dentro del horario del médico y en bloques de 30 minutos.");
        if (citas.existsActiva(medicoId, fecha, hora)) throw new HorarioOcupadoException("Ese horario ya está reservado.");
        return citas.save(new Cita(null, paciente.id(), paciente.nombre(), medico.id(), medico.nombre(), medico.especialidad(), fecha, hora, "PENDIENTE"));
    }
    public Cita cancelar(long id) { return cambiarEstado(id, "CANCELADA"); }
    public Cita atender(long id) {
        Cita cita = obtener(id);
        if (LocalDateTime.of(cita.fecha(), cita.hora()).isAfter(LocalDateTime.now(clock))) throw new ReglaNegocioException("No puedes marcar como atendida una cita futura.");
        return cambiarEstado(id, "ATENDIDA");
    }
    private Cita cambiarEstado(long id, String nuevoEstado) {
        Cita cita = obtener(id);
        if (!"PENDIENTE".equals(cita.estado())) throw new ReglaNegocioException("Solo las citas pendientes pueden cambiar de estado.");
        if (citas.updateEstadoPendiente(id, nuevoEstado) == 0) throw new ConflictoException("La cita cambió de estado. Actualiza la agenda e inténtalo de nuevo.");
        return citas.findById(id).orElseThrow(() -> new ReglaNegocioException("No se encontró la cita."));
    }
    private Cita obtener(long id) { return citas.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("No se encontró la cita.")); }
    private void validarFecha(LocalDate fecha) { if (fecha == null || fecha.isBefore(LocalDate.now(clock))) throw new ReglaNegocioException("La fecha de la cita no puede estar en el pasado."); }
}
