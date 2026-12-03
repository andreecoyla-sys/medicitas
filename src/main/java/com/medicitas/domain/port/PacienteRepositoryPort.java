package com.medicitas.domain.port;

import com.medicitas.domain.model.Paciente;
import java.util.List;
import java.util.Optional;

public interface PacienteRepositoryPort {
    List<Paciente> findAll(String busqueda);
    Optional<Paciente> findById(long id);
    boolean existsByDni(String dni);
    Paciente save(Paciente paciente);
}
