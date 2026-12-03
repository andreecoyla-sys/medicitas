package com.medicitas.domain.model;

import java.time.LocalTime;

public record Medico(Long id, String nombre, Long especialidadId, String especialidad, LocalTime horaInicio, LocalTime horaFin) { }
