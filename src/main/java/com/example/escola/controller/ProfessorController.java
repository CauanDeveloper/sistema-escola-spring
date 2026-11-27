package com.example.escola.controller;

import com.example.escola.model.Professor;
import com.example.escola.repository.ProfessorRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/professores")
public class ProfessorController {

    private final ProfessorRepository professorRepository;

    public ProfessorController(ProfessorRepository professorRepository) {
        this.professorRepository = professorRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("professores", professorRepository.findAll(Sort.by("nome")));
        return "professores/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("professor", new Professor());
        return "professores/form";
    }

    @PostMapping
    public String salvar(@ModelAttribute Professor professor, RedirectAttributes ra) {
        professorRepository.save(professor);
        ra.addFlashAttribute("sucesso", "Professor(a) " + professor.getNome() + " cadastrado(a) com sucesso!");
        return "redirect:/professores";
    }
}
