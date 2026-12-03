package com.medicitas.infrastructure.adapter.in.web;

import com.medicitas.application.usecase.CitaUseCase;
import com.medicitas.application.usecase.EspecialidadUseCase;
import com.medicitas.application.usecase.MedicoUseCase;
import com.medicitas.application.usecase.PacienteUseCase;
import com.medicitas.domain.model.Cita;
import com.medicitas.domain.model.Especialidad;
import com.medicitas.domain.model.Medico;
import com.medicitas.domain.model.Paciente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WebController.class)
@Import(FormatoFecha.class)
class WebControllerTest {
    @Autowired private MockMvc mvc;
    @MockitoBean private PacienteUseCase pacientes;
    @MockitoBean private MedicoUseCase medicos;
    @MockitoBean private EspecialidadUseCase especialidades;
    @MockitoBean private CitaUseCase citas;

    @BeforeEach void prepareViews() {
        var paciente = new Paciente(1L,"Ana Torres","12345678","900000001","ana@example.test");
        var especialidad = new Especialidad(1L,"Medicina general");
        var medico = new Medico(1L,"Dra. Elena Rojas",1L,"Medicina general",LocalTime.of(8,0),LocalTime.of(16,0));
        var cita = new Cita(1L,1L,"Ana Torres",1L,"Dra. Elena Rojas","Medicina general",LocalDate.now().plusDays(1),LocalTime.of(9,0),"PENDIENTE");
        when(pacientes.listar(isNull())).thenReturn(List.of(paciente));
        when(medicos.listar()).thenReturn(List.of(medico));
        when(especialidades.listar()).thenReturn(List.of(especialidad));
        when(citas.listar(isNull())).thenReturn(List.of(cita));
    }

    @Test void rendersAllMainScreens() throws Exception {
        mvc.perform(get("/dashboard")).andExpect(status().isOk());
        mvc.perform(get("/pacientes")).andExpect(status().isOk());
        mvc.perform(get("/medicos")).andExpect(status().isOk());
        mvc.perform(get("/especialidades")).andExpect(status().isOk());
        mvc.perform(get("/reservar-cita")).andExpect(status().isOk());
        mvc.perform(get("/citas")).andExpect(status().isOk());
    }
}
