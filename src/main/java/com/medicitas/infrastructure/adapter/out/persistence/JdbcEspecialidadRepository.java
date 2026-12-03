package com.medicitas.infrastructure.adapter.out.persistence;

import com.medicitas.domain.model.Especialidad;
import com.medicitas.domain.port.EspecialidadRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcEspecialidadRepository implements EspecialidadRepositoryPort {
    private final JdbcTemplate jdbc;
    public JdbcEspecialidadRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    @Override public List<Especialidad> findAll() { return jdbc.query("SELECT id_especialidad,nombre FROM especialidades ORDER BY nombre", (rs,row) -> new Especialidad(rs.getLong(1),rs.getString(2))); }
    @Override public Optional<Especialidad> findById(long id) { return jdbc.query("SELECT id_especialidad,nombre FROM especialidades WHERE id_especialidad=?", (rs,row) -> new Especialidad(rs.getLong(1),rs.getString(2)), id).stream().findFirst(); }
    @Override public boolean existsByNombre(String nombre) { return Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM especialidades WHERE LOWER(nombre)=LOWER(?))", Boolean.class, nombre)); }
    @Override public Especialidad save(Especialidad e) {
        var keys = new GeneratedKeyHolder();
        jdbc.update(connection -> { var statement=connection.prepareStatement("INSERT INTO especialidades(nombre) VALUES(?)", Statement.RETURN_GENERATED_KEYS); statement.setString(1,e.nombre()); return statement; }, keys);
        return new Especialidad(keys.getKey().longValue(), e.nombre());
    }
}
