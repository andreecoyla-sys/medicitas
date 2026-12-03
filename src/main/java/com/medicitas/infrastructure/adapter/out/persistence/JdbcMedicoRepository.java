package com.medicitas.infrastructure.adapter.out.persistence;

import com.medicitas.domain.model.Medico;
import com.medicitas.domain.port.MedicoRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcMedicoRepository implements MedicoRepositoryPort {
    private static final String SELECT = "SELECT m.id_medico,m.nombre,m.id_especialidad,e.nombre especialidad,m.hora_inicio,m.hora_fin FROM medicos m JOIN especialidades e ON e.id_especialidad=m.id_especialidad";
    private final JdbcTemplate jdbc;
    public JdbcMedicoRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    @Override public List<Medico> findAll() { return jdbc.query(SELECT + " ORDER BY m.nombre", this::map); }
    @Override public Optional<Medico> findById(long id) { return jdbc.query(SELECT + " WHERE m.id_medico=?", this::map, id).stream().findFirst(); }
    @Override public Medico save(Medico m) {
        var keys = new GeneratedKeyHolder();
        jdbc.update(connection -> { var statement=connection.prepareStatement("INSERT INTO medicos(nombre,id_especialidad,hora_inicio,hora_fin) VALUES(?,?,?,?)", Statement.RETURN_GENERATED_KEYS); statement.setString(1,m.nombre()); statement.setLong(2,m.especialidadId()); statement.setTime(3,java.sql.Time.valueOf(m.horaInicio())); statement.setTime(4,java.sql.Time.valueOf(m.horaFin())); return statement; }, keys);
        return findById(keys.getKey().longValue()).orElseThrow();
    }
    private Medico map(java.sql.ResultSet rs, int row) throws java.sql.SQLException { return new Medico(rs.getLong("id_medico"), rs.getString("nombre"), rs.getLong("id_especialidad"), rs.getString("especialidad"), rs.getTime("hora_inicio").toLocalTime(), rs.getTime("hora_fin").toLocalTime()); }
}
