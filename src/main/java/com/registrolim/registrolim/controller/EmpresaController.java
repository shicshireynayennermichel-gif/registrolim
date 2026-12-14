package com.registrolim.registrolim.controller;

import com.registrolim.registrolim.entity.Empresa;
import com.registrolim.registrolim.repository.EmpresaRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/empresas")
public class EmpresaController {

    private final EmpresaRepository empresaRepository;

    public EmpresaController(EmpresaRepository empresaRepository) {
        this.empresaRepository = empresaRepository;
    }

    @GetMapping("/nuevo")
    public String mostrarFormulario(Model model) {
        model.addAttribute("empresa", new Empresa());
        return "empresa-form";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Empresa empresa) {
        empresaRepository.save(empresa);
        return "redirect:/empresas/lista";
    }

    @GetMapping("/lista")
    public String listar(Model model) {
        model.addAttribute("empresas", empresaRepository.findAll());
        return "empresa-lista";
    }
}