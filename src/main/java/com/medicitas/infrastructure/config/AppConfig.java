package com.medicitas.infrastructure.config;

import com.medicitas.application.usecase.CitaUseCase;
import com.medicitas.application.usecase.EspecialidadUseCase;
import com.medicitas.application.usecase.MedicoUseCase;
import com.medicitas.application.usecase.PacienteUseCase;
import com.medicitas.domain.port.CitaRepositoryPort;
import com.medicitas.domain.port.EspecialidadRepositoryPort;
import com.medicitas.domain.port.MedicoRepositoryPort;
import com.medicitas.domain.port.PacienteRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class AppConfig {
    @Bean public Clock clock() { return Clock.system(ZoneId.of("America/Lima")); }
    @Bean public PacienteUseCase pacienteUseCase(PacienteRepositoryPort pacientes) { return new PacienteUseCase(pacientes); }
    @Bean public EspecialidadUseCase especialidadUseCase(EspecialidadRepositoryPort especialidades) { return new EspecialidadUseCase(especialidades); }
    @Bean public MedicoUseCase medicoUseCase(MedicoRepositoryPort medicos, EspecialidadRepositoryPort especialidades) { return new MedicoUseCase(medicos, especialidades); }
    @Bean public CitaUseCase citaUseCase(CitaRepositoryPort citas, PacienteRepositoryPort pacientes, MedicoRepositoryPort medicos, Clock clock) { return new CitaUseCase(citas, pacientes, medicos, clock); }
}
