package com.medicitas.infrastructure.adapter.in.web;

import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Component("formatos")
public class FormatoFecha {
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
    public String fecha(LocalDate fecha) { return fecha.format(FECHA); }
    public String hora(LocalTime hora) { return hora.format(HORA); }
}
