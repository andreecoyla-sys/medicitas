package com.medicitas.domain.port;

import com.medicitas.domain.model.Medico;
import java.util.List;
import java.util.Optional;

public interface MedicoRepositoryPort {
    List<Medico> findAll();
    Optional<Medico> findById(long id);
    Medico save(Medico medico);
}
