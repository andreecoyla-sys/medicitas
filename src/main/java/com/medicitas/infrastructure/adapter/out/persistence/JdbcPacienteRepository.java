package com.medicitas.infrastructure.adapter.out.persistence;

import com.medicitas.domain.model.Paciente;
import com.medicitas.domain.port.PacienteRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import java.sql.Statement;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcPacienteRepository implements PacienteRepositoryPort {
    private final JdbcTemplate jdbc;
    public JdbcPacienteRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    @Override public List<Paciente> findAll(String busqueda) {
        String sql = "SELECT id_paciente,nombre,dni,telefono,correo FROM pacientes WHERE (? IS NULL OR nombre LIKE CONCAT('%',?,'%') OR dni LIKE CONCAT('%',?,'%')) ORDER BY nombre";
        return jdbc.query(sql, (rs, row) -> new Paciente(rs.getLong("id_paciente"), rs.getString("nombre"), rs.getString("dni"), rs.getString("telefono"), rs.getString("correo")), busqueda, busqueda, busqueda);
    }
    @Override public Optional<Paciente> findById(long id) {
        return jdbc.query("SELECT id_paciente,nombre,dni,telefono,correo FROM pacientes WHERE id_paciente=?", (rs, row) -> new Paciente(rs.getLong("id_paciente"), rs.getString("nombre"), rs.getString("dni"), rs.getString("telefono"), rs.getString("correo")), id).stream().findFirst();
    }
    @Override public boolean existsByDni(String dni) { return Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM pacientes WHERE dni=?)", Boolean.class, dni)); }
    @Override public Paciente save(Paciente p) {
        var keys = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            var statement = connection.prepareStatement("INSERT INTO pacientes(nombre,dni,telefono,correo) VALUES(?,?,?,?)", Statement.RETURN_GENERATED_KEYS);
            statement.setString(1,p.nombre()); statement.setString(2,p.dni()); statement.setString(3,p.telefono()); statement.setString(4,p.correo());
            return statement;
        }, keys);
        return new Paciente(keys.getKey().longValue(), p.nombre(), p.dni(), p.telefono(), p.correo());
    }
}
