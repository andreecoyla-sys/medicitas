package com.medicitas.infrastructure.adapter.out.persistence;

import com.medicitas.application.usecase.HorarioOcupadoException;
import com.medicitas.domain.model.Cita;
import com.medicitas.domain.port.CitaRepositoryPort;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import java.sql.Statement;
import java.sql.Date;
import java.sql.Time;
import java.util.List;
import java.util.Optional;
import java.time.LocalDate;
import java.time.LocalTime;

@Repository
public class JdbcCitaRepository implements CitaRepositoryPort {
    private static final String SELECT = "SELECT c.id_cita,c.id_paciente,p.nombre paciente,c.id_medico,m.nombre medico,e.nombre especialidad,c.fecha,c.hora,c.estado FROM citas c JOIN pacientes p ON p.id_paciente=c.id_paciente JOIN medicos m ON m.id_medico=c.id_medico JOIN especialidades e ON e.id_especialidad=m.id_especialidad";
    private final JdbcTemplate jdbc;
    public JdbcCitaRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    @Override public List<Cita> findAll(String estado) { return jdbc.query(SELECT + " WHERE (? IS NULL OR c.estado=?) ORDER BY c.fecha,c.hora", this::map, estado, estado); }
    @Override public List<Cita> findByPaciente(long id) { return jdbc.query(SELECT + " WHERE c.id_paciente=? ORDER BY c.fecha,c.hora", this::map, id); }
    @Override public List<Cita> findByMedico(long id) { return jdbc.query(SELECT + " WHERE c.id_medico=? ORDER BY c.fecha,c.hora", this::map, id); }
    @Override public List<LocalTime> findHorasOcupadas(long medicoId, LocalDate fecha) { return jdbc.query("SELECT hora FROM citas WHERE id_medico=? AND fecha=? AND estado<>'CANCELADA'", (rs,row) -> rs.getTime(1).toLocalTime(), medicoId, Date.valueOf(fecha)); }
    @Override public Optional<Cita> findById(long id) { return jdbc.query(SELECT + " WHERE c.id_cita=?", this::map, id).stream().findFirst(); }
    @Override public boolean existsActiva(long medicoId, LocalDate fecha, LocalTime hora) { return Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM citas WHERE id_medico=? AND fecha=? AND hora=? AND estado<>'CANCELADA')", Boolean.class, medicoId, Date.valueOf(fecha), Time.valueOf(hora))); }
    @Override public Cita save(Cita c) {
        var keys = new GeneratedKeyHolder();
        try {
            jdbc.update(connection -> { var statement=connection.prepareStatement("INSERT INTO citas(id_paciente,id_medico,fecha,hora,estado) VALUES(?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS); statement.setLong(1,c.pacienteId()); statement.setLong(2,c.medicoId()); statement.setDate(3,Date.valueOf(c.fecha())); statement.setTime(4,Time.valueOf(c.hora())); statement.setString(5,c.estado()); return statement; }, keys);
        } catch (DuplicateKeyException ex) {
            throw new HorarioOcupadoException("Ese horario acaba de ser reservado. Elige otro horario.");
        }
        return findById(keys.getKey().longValue()).orElseThrow();
    }
    @Override public int updateEstadoPendiente(long id, String estado) { return jdbc.update("UPDATE citas SET estado=? WHERE id_cita=? AND estado='PENDIENTE'", estado, id); }
    @Override public long countByEstado(String estado) { return jdbc.queryForObject("SELECT COUNT(*) FROM citas WHERE estado=?", Long.class, estado); }
    private Cita map(java.sql.ResultSet rs, int row) throws java.sql.SQLException { return new Cita(rs.getLong("id_cita"),rs.getLong("id_paciente"),rs.getString("paciente"),rs.getLong("id_medico"),rs.getString("medico"),rs.getString("especialidad"),rs.getDate("fecha").toLocalDate(),rs.getTime("hora").toLocalTime(),rs.getString("estado")); }
}
