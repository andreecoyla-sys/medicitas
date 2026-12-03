package com.medicitas.application.usecase;

import com.medicitas.domain.model.Paciente;
import com.medicitas.domain.port.PacienteRepositoryPort;
import java.util.List;

public class PacienteUseCase {
    private final PacienteRepositoryPort pacientes;
    public PacienteUseCase(PacienteRepositoryPort pacientes) { this.pacientes = pacientes; }
    public List<Paciente> listar(String busqueda) { return pacientes.findAll(limpiar(busqueda)); }
    public Paciente obtener(long id) { return pacientes.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el paciente.")); }
    public Paciente registrar(String nombre, String dni, String telefono, String correo) {
        nombre = requerido(nombre, "El nombre es obligatorio.");
        dni = requerido(dni, "El DNI es obligatorio.");
        if (!dni.matches("\\d{8}")) throw new ReglaNegocioException("El DNI debe tener exactamente 8 dígitos.");
        if (pacientes.existsByDni(dni)) throw new ConflictoException("Ya existe un paciente con ese DNI.");
        return pacientes.save(new Paciente(null, nombre, dni, limpiar(telefono), limpiar(correo)));
    }
    private static String requerido(String value, String error) { if (value == null || value.isBlank()) throw new ReglaNegocioException(error); return value.trim(); }
    private static String limpiar(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
