package com.medicitas.domain.port;

import com.medicitas.domain.model.Especialidad;
import java.util.List;
import java.util.Optional;

public interface EspecialidadRepositoryPort {
    List<Especialidad> findAll();
    Optional<Especialidad> findById(long id);
    boolean existsByNombre(String nombre);
    Especialidad save(Especialidad especialidad);
}
