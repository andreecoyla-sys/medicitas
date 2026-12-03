package com.medicitas.application.usecase;

import com.medicitas.domain.model.Medico;
import com.medicitas.domain.port.EspecialidadRepositoryPort;
import com.medicitas.domain.port.MedicoRepositoryPort;
import java.time.LocalTime;
import java.util.List;

public class MedicoUseCase {
    private final MedicoRepositoryPort medicos;
    private final EspecialidadRepositoryPort especialidades;
    public MedicoUseCase(MedicoRepositoryPort medicos, EspecialidadRepositoryPort especialidades) { this.medicos = medicos; this.especialidades = especialidades; }
    public List<Medico> listar() { return medicos.findAll(); }
    public Medico obtener(long id) { return medicos.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el médico.")); }
    public Medico registrar(String nombre, long especialidadId, LocalTime inicio, LocalTime fin) {
        if (nombre == null || nombre.isBlank()) throw new ReglaNegocioException("El nombre del médico es obligatorio.");
        if (inicio == null || fin == null || !inicio.isBefore(fin)) throw new ReglaNegocioException("La hora de inicio debe ser anterior a la hora de fin.");
        var especialidad = especialidades.findById(especialidadId).orElseThrow(() -> new RecursoNoEncontradoException("Selecciona una especialidad existente."));
        return medicos.save(new Medico(null, nombre.trim(), especialidad.id(), especialidad.nombre(), inicio, fin));
    }
}
