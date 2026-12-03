package com.medicitas.domain.port;

import com.medicitas.domain.model.Cita;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface CitaRepositoryPort {
    List<Cita> findAll(String estado);
    List<Cita> findByPaciente(long pacienteId);
    List<Cita> findByMedico(long medicoId);
    List<LocalTime> findHorasOcupadas(long medicoId, LocalDate fecha);
    Optional<Cita> findById(long id);
    boolean existsActiva(long medicoId, LocalDate fecha, LocalTime hora);
    Cita save(Cita cita);
    int updateEstadoPendiente(long id, String estado);
    long countByEstado(String estado);
}
