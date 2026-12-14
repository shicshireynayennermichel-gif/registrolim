
package com.registrolim.registrolim.controller;

import com.registrolim.registrolim.entity.Servicio;
import com.registrolim.registrolim.repository.ServicioRepository;
import com.registrolim.registrolim.repository.EquipoRepository;
import com.registrolim.registrolim.repository.EmpresaRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;


@Controller
@RequestMapping("/servicios")
public class ServicioController {

    private final ServicioRepository servicioRepository;
    private final EquipoRepository equipoRepository;
    private final EmpresaRepository empresaRepository;

    public ServicioController(
            ServicioRepository servicioRepository,
            EquipoRepository equipoRepository,
            EmpresaRepository empresaRepository) {

        this.servicioRepository = servicioRepository;
        this.equipoRepository = equipoRepository;
        this.empresaRepository = empresaRepository;
    }


    @GetMapping("/nuevo")
    public String mostrarFormulario(
            @RequestParam(required = false) Long equipoId,
            Model model) {

        Servicio servicio = new Servicio();

        if (equipoId != null) {
            servicio.setEquipoId(equipoId);
        }

        model.addAttribute("servicio", servicio);
        model.addAttribute("equipos", equipoRepository.findAll());

        return "servicio-form";
    }


    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Servicio servicio) {

        if (servicio.getFechaIngreso() == null) {
            servicio.setFechaIngreso(LocalDate.now());
        }

        // Garantía automática existente
        // LAYMANP no ofrece garantía en estos servicios
        servicio.setGarantiaHasta(null);

        servicioRepository.save(servicio);

        return "redirect:/servicios/lista";
    }

    @GetMapping("/lista")
    public String listar(Model model) {

        model.addAttribute(
                "servicios",
                servicioRepository.findAll()
        );

        return "servicio-lista";
    }

    @GetMapping("/buscar")
    public String buscar(
            @RequestParam(required = false, defaultValue = "") String termino,
            Model model) {

        termino = termino.trim();

        List<Servicio> resultados = List.of();

        if (!termino.isEmpty()) {

            resultados = servicioRepository.buscarPorPalabraOSerie(termino);

            for (Servicio servicio : resultados) {

                if (servicio.getEquipoId() != null) {

                    equipoRepository.findById(servicio.getEquipoId())
                            .ifPresent(equipo -> {

                                servicio.setEquipoSerie(equipo.getSerie());
                                servicio.setEquipoModelo(equipo.getModelo());
                                servicio.setEquipoMarca(equipo.getMarca());

                            });
                }
            }
        }

        model.addAttribute("resultados", resultados);
        model.addAttribute("termino", termino);

        return "servicio-buscar";
    }
    @GetMapping("/informe/{id}")
    public String generarInforme(@PathVariable Long id, Model model) {

        Servicio servicio = servicioRepository.findById(id).orElse(null);

        if (servicio == null) {
            return "redirect:/servicios/lista";
        }

        model.addAttribute("servicio", servicio);

        if (servicio.getEquipoId() != null) {

            equipoRepository.findById(servicio.getEquipoId())
                    .ifPresent(equipo -> {

                        model.addAttribute("equipo", equipo);

                        if (equipo.getEmpresaId() != null) {
                            empresaRepository.findById(equipo.getEmpresaId())
                                    .ifPresent(empresa ->
                                            model.addAttribute("empresa", empresa));
                        }
                    });
        }

        model.addAttribute("fechaInforme", LocalDate.now());

        return "informe-servicio";
    }

    @PostMapping("/actualizar-estado/{id}")
    public String actualizarEstado(
            @PathVariable Long id,
            @RequestParam String estado,
            org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {

        Servicio servicio = servicioRepository.findById(id).orElse(null);

        if (servicio == null) {
            return "redirect:/servicios/lista";
        }

        List<String> estadosPermitidos = List.of(
                "INICIO",
                "REALIZADO",
                "SOLUCIONADO",
                "REVISADO",
                "ENTREGADO"
        );

        if (!estadosPermitidos.contains(estado)) {
            redirectAttributes.addFlashAttribute(
                    "errorEstado",
                    "El estado seleccionado no es válido."
            );

            return "redirect:/servicios/lista";
        }

        servicio.setEstado(estado);
        servicioRepository.save(servicio);

        redirectAttributes.addFlashAttribute(
                "mensajeEstado",
                "Estado del servicio actualizado correctamente."
        );

        return "redirect:/servicios/lista";
    }


}
