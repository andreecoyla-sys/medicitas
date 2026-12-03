package com.medicitas.infrastructure.adapter.in.web;

import com.medicitas.application.usecase.*;
import com.medicitas.domain.model.Cita;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.stream.Collectors;

@Controller
public class WebController {
    private final PacienteUseCase pacientes;
    private final MedicoUseCase medicos;
    private final EspecialidadUseCase especialidades;
    private final CitaUseCase citas;
    public WebController(PacienteUseCase pacientes, MedicoUseCase medicos, EspecialidadUseCase especialidades, CitaUseCase citas) {
        this.pacientes=pacientes; this.medicos=medicos; this.especialidades=especialidades; this.citas=citas;
    }
    @GetMapping("/") public String inicio() { return "redirect:/dashboard"; }
    @GetMapping("/dashboard") public String dashboard(Model model) {
        LocalDate hoy=LocalDate.now(ZoneId.of("America/Lima"));
        var todas=citas.listar(null);
        model.addAttribute("totalPacientes", pacientes.listar(null).size());
        var listaMedicos=medicos.listar();
        model.addAttribute("totalMedicos", listaMedicos.size());
        model.addAttribute("medicosPorEspecialidad", listaMedicos.stream().collect(Collectors.groupingBy(m -> m.especialidad(), Collectors.counting())));
        model.addAttribute("pendientes", todas.stream().filter(c -> c.estado().equals("PENDIENTE")).count());
        model.addAttribute("atendidas", todas.stream().filter(c -> c.estado().equals("ATENDIDA")).count());
        model.addAttribute("proximas", todas.stream().filter(c -> !c.fecha().isBefore(hoy) && !c.estado().equals("CANCELADA")).sorted(Comparator.comparing(Cita::fecha).thenComparing(Cita::hora)).limit(6).toList());
        model.addAttribute("hoy", hoy);
        return "dashboard";
    }
    @GetMapping("/pacientes") public String pacientes(@RequestParam(required=false) String busqueda, Model model) { model.addAttribute("pacientes", pacientes.listar(busqueda)); model.addAttribute("busqueda", busqueda); return "pacientes"; }
    @PostMapping("/pacientes") public String registrarPaciente(@RequestParam String nombre,@RequestParam String dni,@RequestParam(required=false) String telefono,@RequestParam(required=false) String correo,RedirectAttributes flash) {
        try { pacientes.registrar(nombre,dni,telefono,correo); flash.addFlashAttribute("mensaje","Paciente registrado correctamente."); }
        catch (RuntimeException ex) { flash.addFlashAttribute("error", ex.getMessage()); }
        return "redirect:/pacientes";
    }
    @GetMapping("/medicos") public String medicos(Model model) { model.addAttribute("medicos",medicos.listar()); model.addAttribute("especialidades",especialidades.listar()); return "medicos"; }
    @PostMapping("/medicos") public String registrarMedico(@RequestParam String nombre,@RequestParam long especialidadId,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.TIME) LocalTime horaInicio,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.TIME) LocalTime horaFin,RedirectAttributes flash) {
        try { medicos.registrar(nombre,especialidadId,horaInicio,horaFin); flash.addFlashAttribute("mensaje","Médico registrado correctamente."); }
        catch (RuntimeException ex) { flash.addFlashAttribute("error",ex.getMessage()); }
        return "redirect:/medicos";
    }
    @GetMapping("/especialidades") public String especialidades(Model model) { model.addAttribute("especialidades",especialidades.listar()); return "especialidades"; }
    @PostMapping("/especialidades") public String registrarEspecialidad(@RequestParam String nombre,RedirectAttributes flash) {
        try { especialidades.registrar(nombre); flash.addFlashAttribute("mensaje","Especialidad registrada correctamente."); }
        catch (RuntimeException ex) { flash.addFlashAttribute("error",ex.getMessage()); }
        return "redirect:/especialidades";
    }
    @GetMapping("/reservar-cita") public String reservar(Model model) { model.addAttribute("pacientes",pacientes.listar(null)); model.addAttribute("medicos",medicos.listar()); model.addAttribute("especialidades",especialidades.listar()); model.addAttribute("fechaMinima",LocalDate.now()); return "reservar-cita"; }
    @PostMapping("/reservar-cita") public String reservar(@RequestParam long pacienteId,@RequestParam long medicoId,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate fecha,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.TIME) LocalTime hora,RedirectAttributes flash) {
        try { citas.registrar(pacienteId,medicoId,fecha,hora); flash.addFlashAttribute("mensaje","Cita reservada correctamente."); }
        catch (RuntimeException ex) { flash.addFlashAttribute("error",ex.getMessage()); }
        return "redirect:/citas";
    }
    @GetMapping("/citas") public String citas(@RequestParam(required=false) String estado,Model model) { model.addAttribute("citas",citas.listar(estado)); model.addAttribute("estado",estado); return "citas"; }
    @PostMapping("/citas/{id}/cancelar") public String cancelar(@PathVariable long id,RedirectAttributes flash) {
        try { citas.cancelar(id); flash.addFlashAttribute("mensaje","Cita cancelada. El horario quedó disponible."); }
        catch (RuntimeException ex) { flash.addFlashAttribute("error",ex.getMessage()); }
        return "redirect:/citas";
    }
    @PostMapping("/citas/{id}/atender") public String atender(@PathVariable long id,RedirectAttributes flash) {
        try { citas.atender(id); flash.addFlashAttribute("mensaje","Cita marcada como atendida."); }
        catch (RuntimeException ex) { flash.addFlashAttribute("error",ex.getMessage()); }
        return "redirect:/citas";
    }
}
