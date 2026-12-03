package com.medicitas.infrastructure.adapter.in.rest;

import com.medicitas.application.usecase.ReglaNegocioException;
import com.medicitas.application.usecase.ConflictoException;
import com.medicitas.application.usecase.RecursoNoEncontradoException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice(basePackages = "com.medicitas.infrastructure.adapter.in.rest")
public class ApiExceptionHandler {
    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<Map<String,String>> regla(ReglaNegocioException ex) { return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage())); }
    @ExceptionHandler(ConflictoException.class)
    public ResponseEntity<Map<String,String>> conflicto(ConflictoException ex) { return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage())); }
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<Map<String,String>> noEncontrado(RecursoNoEncontradoException ex) { return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage())); }
    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<Map<String,String>> duplicado(DuplicateKeyException ex) { return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "El registro ya existe o el horario acaba de ser reservado.")); }
    @ExceptionHandler(DataAccessResourceFailureException.class)
    public ResponseEntity<Map<String,String>> baseDatosNoDisponible(DataAccessResourceFailureException ex) { return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of("error", "No se pudo conectar con MySQL. Comprueba que esté iniciado y revisa MEDICITAS_DB_URL, MEDICITAS_DB_USER y MEDICITAS_DB_PASSWORD.")); }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String,String>> validacion(MethodArgumentNotValidException ex) {
        Map<String,String> errores = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) errores.putIfAbsent(error.getField(), error.getDefaultMessage());
        return ResponseEntity.badRequest().body(errores);
    }
}
