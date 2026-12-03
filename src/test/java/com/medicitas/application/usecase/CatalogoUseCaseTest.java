package com.medicitas.application.usecase;

import com.medicitas.domain.port.EspecialidadRepositoryPort;
import com.medicitas.domain.port.MedicoRepositoryPort;
import com.medicitas.domain.port.PacienteRepositoryPort;
import org.junit.jupiter.api.Test;
import java.time.LocalTime;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class CatalogoUseCaseTest {
    private final PacienteRepositoryPort pacientes=mock(PacienteRepositoryPort.class);
    private final EspecialidadRepositoryPort especialidades=mock(EspecialidadRepositoryPort.class);
    private final MedicoRepositoryPort medicos=mock(MedicoRepositoryPort.class);

    @Test void rejectsPatientDniWithWrongLength() {
        var useCase=new PacienteUseCase(pacientes);
        assertThrows(ReglaNegocioException.class,()->useCase.registrar("Ana Torres","1234567",null,null));
        verify(pacientes,never()).save(any());
    }

    @Test void rejectsDuplicatePatientDni() {
        when(pacientes.existsByDni("12345678")).thenReturn(true);
        var useCase=new PacienteUseCase(pacientes);
        assertThrows(ConflictoException.class,()->useCase.registrar("Ana Torres","12345678",null,null));
        verify(pacientes,never()).save(any());
    }

    @Test void rejectsDuplicateSpecialtyName() {
        when(especialidades.existsByNombre("Cardiología")).thenReturn(true);
        var useCase=new EspecialidadUseCase(especialidades);
        assertThrows(ConflictoException.class,()->useCase.registrar("Cardiología"));
        verify(especialidades,never()).save(any());
    }

    @Test void rejectsMedicalScheduleWithEndBeforeStart() {
        var useCase=new MedicoUseCase(medicos,especialidades);
        assertThrows(ReglaNegocioException.class,()->useCase.registrar("Dra. Ana Rojas",1,LocalTime.of(17,0),LocalTime.of(8,0)));
        verify(especialidades,never()).findById(anyLong());
        verify(medicos,never()).save(any());
    }
}
