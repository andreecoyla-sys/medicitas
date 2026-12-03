CREATE DATABASE IF NOT EXISTS medicitas CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE medicitas;

CREATE TABLE IF NOT EXISTS pacientes (
  id_paciente BIGINT PRIMARY KEY AUTO_INCREMENT,
  nombre VARCHAR(100) NOT NULL,
  dni VARCHAR(8) NOT NULL UNIQUE,
  telefono VARCHAR(15),
  correo VARCHAR(100),
  CONSTRAINT chk_pacientes_dni CHECK (dni REGEXP '^[0-9]{8}$')
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS especialidades (
  id_especialidad BIGINT PRIMARY KEY AUTO_INCREMENT,
  nombre VARCHAR(100) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS medicos (
  id_medico BIGINT PRIMARY KEY AUTO_INCREMENT,
  nombre VARCHAR(100) NOT NULL,
  id_especialidad BIGINT NOT NULL,
  hora_inicio TIME NOT NULL,
  hora_fin TIME NOT NULL,
  CONSTRAINT fk_medicos_especialidad FOREIGN KEY (id_especialidad) REFERENCES especialidades(id_especialidad),
  CONSTRAINT chk_medico_horario CHECK (hora_inicio < hora_fin),
  CONSTRAINT uq_medico_nombre_especialidad UNIQUE (nombre, id_especialidad)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS citas (
  id_cita BIGINT PRIMARY KEY AUTO_INCREMENT,
  id_paciente BIGINT NOT NULL,
  id_medico BIGINT NOT NULL,
  fecha DATE NOT NULL,
  hora TIME NOT NULL,
  estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
  hora_ocupada TIME GENERATED ALWAYS AS (CASE WHEN estado = 'CANCELADA' THEN NULL ELSE hora END) STORED,
  CONSTRAINT fk_citas_paciente FOREIGN KEY (id_paciente) REFERENCES pacientes(id_paciente),
  CONSTRAINT fk_citas_medico FOREIGN KEY (id_medico) REFERENCES medicos(id_medico),
  CONSTRAINT chk_cita_estado CHECK (estado IN ('PENDIENTE','CANCELADA','ATENDIDA')),
  CONSTRAINT uq_medico_fecha_horario UNIQUE (id_medico, fecha, hora_ocupada),
  INDEX idx_citas_paciente (id_paciente, fecha),
  INDEX idx_citas_fecha (fecha, estado)
) ENGINE=InnoDB;

INSERT INTO especialidades(nombre) VALUES ('Medicina general'),('Pediatría'),('Cardiología'),('Dermatología')
ON DUPLICATE KEY UPDATE nombre=VALUES(nombre);
INSERT IGNORE INTO pacientes(nombre,dni,telefono,correo) VALUES
 ('Ana Torres','12345678','900000001','ana.torres@example.test'),
 ('Diego Paredes','23456789','900000002','diego.paredes@example.test'),
 ('Lucía Mendoza','34567890','900000003','lucia.mendoza@example.test');
INSERT IGNORE INTO medicos(nombre,id_especialidad,hora_inicio,hora_fin)
 SELECT 'Dra. Elena Rojas',id_especialidad,'08:00:00','16:00:00' FROM especialidades WHERE nombre='Medicina general';
INSERT IGNORE INTO medicos(nombre,id_especialidad,hora_inicio,hora_fin)
 SELECT 'Dr. Andrés Vega',id_especialidad,'09:00:00','17:00:00' FROM especialidades WHERE nombre='Pediatría';
INSERT IGNORE INTO medicos(nombre,id_especialidad,hora_inicio,hora_fin)
 SELECT 'Dra. Mariana Salas',id_especialidad,'08:30:00','15:30:00' FROM especialidades WHERE nombre='Cardiología';
INSERT IGNORE INTO citas(id_paciente,id_medico,fecha,hora,estado)
 SELECT p.id_paciente,m.id_medico,DATE_ADD(CURRENT_DATE, INTERVAL 7 DAY),'09:00:00','PENDIENTE'
 FROM pacientes p CROSS JOIN medicos m JOIN especialidades e ON e.id_especialidad=m.id_especialidad
 WHERE p.dni='12345678' AND e.nombre='Medicina general';

