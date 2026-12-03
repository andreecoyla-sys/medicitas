package com.medicitas.application.usecase;

import com.medicitas.domain.model.Especialidad;
import com.medicitas.domain.port.EspecialidadRepositoryPort;
import java.util.List;

public class EspecialidadUseCase {
    private final EspecialidadRepositoryPort especialidades;
    public EspecialidadUseCase(EspecialidadRepositoryPort especialidades) { this.especialidades = especialidades; }
    public List<Especialidad> listar() { return especialidades.findAll(); }
    public Especialidad obtener(long id) { return especialidades.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("No se encontró la especialidad.")); }
    public Especialidad registrar(String nombre) {
        if (nombre == null || nombre.isBlank()) throw new ReglaNegocioException("El nombre de la especialidad es obligatorio.");
        nombre = nombre.trim();
        if (especialidades.existsByNombre(nombre)) throw new ConflictoException("Ya existe una especialidad con ese nombre.");
        return especialidades.save(new Especialidad(null, nombre));
    }
}
