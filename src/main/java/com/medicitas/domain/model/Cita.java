package com.medicitas.domain.model;

import java.time.LocalDate;
import java.time.LocalTime;

public record Cita(Long id, Long pacienteId, String paciente, Long medicoId, String medico,
                   String especialidad, LocalDate fecha, LocalTime hora, String estado) { }
