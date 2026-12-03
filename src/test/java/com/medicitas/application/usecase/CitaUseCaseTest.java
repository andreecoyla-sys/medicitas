package com.medicitas.application.usecase;

import com.medicitas.domain.model.Cita;
import com.medicitas.domain.model.Medico;
import com.medicitas.domain.model.Paciente;
import com.medicitas.domain.port.CitaRepositoryPort;
import com.medicitas.domain.port.MedicoRepositoryPort;
import com.medicitas.domain.port.PacienteRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Optional;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class CitaUseCaseTest {
    private final CitaRepositoryPort citas = mock(CitaRepositoryPort.class);
    private final PacienteRepositoryPort pacientes = mock(PacienteRepositoryPort.class);
    private final MedicoRepositoryPort medicos = mock(MedicoRepositoryPort.class);
    private final Clock clock = Clock.fixed(Instant.parse("2026-11-20T17:00:00Z"), ZoneId.of("America/Lima"));
    private CitaUseCase useCase;

    @BeforeEach void setUp() {
        useCase = new CitaUseCase(citas, pacientes, medicos, clock);
        when(pacientes.findById(1)).thenReturn(Optional.of(new Paciente(1L,"Ana Torres","12345678",null,null)));
        when(medicos.findById(2)).thenReturn(Optional.of(new Medico(2L,"Dra. Elena Rojas",3L,"Medicina general",LocalTime.of(8,0),LocalTime.of(10,0))));
    }

    @Test void rejectsAppointmentInThePast() {
        assertThrows(ReglaNegocioException.class, () -> useCase.registrar(1,2,LocalDate.of(2026,11,19),LocalTime.of(8,0)));
        verify(citas, never()).save(any());
    }

    @Test void rejectsAnAlreadyElapsedTimeToday() {
        assertThrows(ReglaNegocioException.class, () -> useCase.registrar(1,2,LocalDate.of(2026,11,20),LocalTime.of(11,0)));
        verify(citas, never()).save(any());
    }

    @Test void rejectsTimesOutsideThirtyMinuteSlots() {
        assertThrows(ReglaNegocioException.class, () -> useCase.registrar(1,2,LocalDate.of(2026,11,21),LocalTime.of(8,15)));
        verify(citas, never()).save(any());
    }

    @Test void createsPendingAppointmentForAnAvailableSlot() {
        when(citas.existsActiva(2,LocalDate.of(2026,11,21),LocalTime.of(8,0))).thenReturn(false);
        Cita expected = new Cita(9L,1L,"Ana Torres",2L,"Dra. Elena Rojas","Medicina general",LocalDate.of(2026,11,21),LocalTime.of(8,0),"PENDIENTE");
        when(citas.save(any(Cita.class))).thenReturn(expected);
        Cita created = useCase.registrar(1,2,LocalDate.of(2026,11,21),LocalTime.of(8,0));
        assertEquals("PENDIENTE", created.estado());
        verify(citas).save(any(Cita.class));
    }

    @Test void rejectsAlreadyOccupiedSlot() {
        when(citas.existsActiva(2,LocalDate.of(2026,11,21),LocalTime.of(8,0))).thenReturn(true);
        assertThrows(HorarioOcupadoException.class, () -> useCase.registrar(1,2,LocalDate.of(2026,11,21),LocalTime.of(8,0)));
        verify(citas, never()).save(any());
    }

    @Test void onlyReturnsFreeSlotsWithinTheDoctorSchedule() {
        LocalDate tomorrow=LocalDate.of(2026,11,21);
        when(citas.findHorasOcupadas(2,tomorrow)).thenReturn(List.of(LocalTime.of(8,30)));
        assertEquals(List.of(LocalTime.of(8,0),LocalTime.of(9,0),LocalTime.of(9,30)), useCase.disponibilidad(2,tomorrow));
    }

    @Test void cannotMarkFutureAppointmentAsAttended() {
        Cita futura = new Cita(5L,1L,"Ana Torres",2L,"Dra. Elena Rojas","Medicina general",LocalDate.of(2026,11,21),LocalTime.of(8,0),"PENDIENTE");
        when(citas.findById(5)).thenReturn(Optional.of(futura));
        assertThrows(ReglaNegocioException.class, () -> useCase.atender(5));
        verify(citas, never()).updateEstadoPendiente(anyLong(),anyString());
    }

    @Test void cancellationReleasesOnlyAPendingAppointment() {
        Cita pendiente=new Cita(5L,1L,"Ana Torres",2L,"Dra. Elena Rojas","Medicina general",LocalDate.of(2026,11,21),LocalTime.of(8,0),"PENDIENTE");
        Cita cancelada=new Cita(5L,1L,"Ana Torres",2L,"Dra. Elena Rojas","Medicina general",LocalDate.of(2026,11,21),LocalTime.of(8,0),"CANCELADA");
        when(citas.findById(5)).thenReturn(Optional.of(pendiente),Optional.of(cancelada));
        when(citas.updateEstadoPendiente(5,"CANCELADA")).thenReturn(1);
        assertEquals("CANCELADA",useCase.cancelar(5).estado());
        verify(citas).updateEstadoPendiente(5,"CANCELADA");
    }

    @Test void cannotCancelAlreadyAttendedAppointment() {
        Cita atendida=new Cita(5L,1L,"Ana Torres",2L,"Dra. Elena Rojas","Medicina general",LocalDate.of(2026,11,19),LocalTime.of(8,0),"ATENDIDA");
        when(citas.findById(5)).thenReturn(Optional.of(atendida));
        assertThrows(ReglaNegocioException.class, () -> useCase.cancelar(5));
        verify(citas, never()).updateEstadoPendiente(anyLong(),anyString());
    }
}
