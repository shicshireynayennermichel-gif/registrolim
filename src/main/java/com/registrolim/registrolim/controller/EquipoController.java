
package com.registrolim.registrolim.controller;

import com.registrolim.registrolim.entity.Equipo;
import com.registrolim.registrolim.repository.EmpresaRepository;
import com.registrolim.registrolim.repository.EquipoRepository;
import com.registrolim.registrolim.repository.ServicioRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/equipos")
public class EquipoController {

    private final EquipoRepository equipoRepository;
    private final EmpresaRepository empresaRepository;
    private final ServicioRepository servicioRepository;

    public EquipoController(EquipoRepository equipoRepository,
                            EmpresaRepository empresaRepository,
                            ServicioRepository servicioRepository) {
        this.equipoRepository = equipoRepository;
        this.empresaRepository = empresaRepository;
        this.servicioRepository = servicioRepository;
    }

    @GetMapping("/nuevo")
    public String mostrarFormulario(Model model) {

        model.addAttribute("equipo", new Equipo());
        model.addAttribute("empresas", empresaRepository.findAll());

        return "equipo-form";
    }


    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Equipo equipo,
                          org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {

        String serie = equipo.getSerie().trim();
        equipo.setSerie(serie);

        if (equipoRepository.existsBySerie(serie)) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Este equipo ya se encuentra registrado. Verifica el número de serie."
            );

            return "redirect:/equipos/nuevo";
        }

        equipoRepository.save(equipo);

        return "redirect:/equipos/lista";
    }

    @GetMapping("/lista")
    public String listar(Model model) {

        model.addAttribute("equipos", equipoRepository.findAll());

        return "equipo-lista";
    }

    // Mostrar ficha técnica e historial del equipo

    @GetMapping("/ficha/{id}")
    public String verFicha(@PathVariable Long id, Model model) {

        Equipo equipo = equipoRepository.findById(id).orElse(null);

        if (equipo == null) {
            return "redirect:/equipos/lista";
        }

        model.addAttribute("equipo", equipo);

        // Buscar la empresa a la que pertenece el equipo
        if (equipo.getEmpresaId() != null) {
            empresaRepository.findById(equipo.getEmpresaId())
                    .ifPresent(empresa -> model.addAttribute("empresa", empresa));
        }

        model.addAttribute("servicios",
                servicioRepository.findByEquipoIdOrderByFechaIngresoDesc(id));

        return "equipo-ficha";
    }
    // Generar informe técnico individual del equipo
    @GetMapping("/informe/{id}")
    public String generarInforme(@PathVariable Long id, Model model) {

        Equipo equipo = equipoRepository.findById(id).orElse(null);

        if (equipo == null) {
            return "redirect:/equipos/lista";
        }

        model.addAttribute("equipo", equipo);

        // Obtener empresa propietaria
        if (equipo.getEmpresaId() != null) {
            empresaRepository.findById(equipo.getEmpresaId())
                    .ifPresent(empresa -> model.addAttribute("empresa", empresa));
        }

        // Obtener todo el historial de servicios
        var servicios = servicioRepository
                .findByEquipoIdOrderByFechaIngresoDesc(id);

        model.addAttribute("servicios", servicios);
        model.addAttribute("totalServicios", servicios.size());
        model.addAttribute("fechaInforme", java.time.LocalDate.now());

        return "informe-tecnico";
    }

    @PostMapping("/actualizar-estado/{id}")
    public String actualizarEstado(
            @PathVariable Long id,
            @RequestParam String estado,
            @RequestParam(required = false) java.time.LocalDate fechaBaja,
            @RequestParam(required = false) String motivoBaja,
            org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {

        Equipo equipo = equipoRepository.findById(id).orElse(null);

        if (equipo == null) {
            return "redirect:/equipos/lista";
        }

        if (!java.util.List.of(
                "EN ALMACEN", "ALQUILADO", "ACTIVO", "DE BAJA"
        ).contains(estado)) {
            redirectAttributes.addFlashAttribute("errorEstado", "Estado no válido.");
            return "redirect:/equipos/ficha/" + id;
        }

        if ("DE BAJA".equals(estado)) {

            if (fechaBaja == null || motivoBaja == null || motivoBaja.isBlank()) {
                redirectAttributes.addFlashAttribute(
                        "errorEstado",
                        "Para dar de baja el equipo debes indicar la fecha y el motivo."
                );
                return "redirect:/equipos/ficha/" + id;
            }

            equipo.setFechaBaja(fechaBaja);
            equipo.setMotivoBaja(motivoBaja.trim());
        }

        equipo.setEstado(estado);
        equipoRepository.save(equipo);

        redirectAttributes.addFlashAttribute(
                "mensajeEstado",
                "Estado del equipo actualizado correctamente."
        );

        return "redirect:/equipos/ficha/" + id;
    }


}
