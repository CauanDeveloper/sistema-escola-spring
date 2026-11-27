package com.example.escola.controller;

import com.example.escola.model.Turma;
import com.example.escola.repository.ProfessorRepository;
import com.example.escola.repository.TurmaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/turmas")
public class TurmaController {

    private final TurmaRepository turmaRepository;
    private final ProfessorRepository professorRepository;

    public TurmaController(TurmaRepository turmaRepository, ProfessorRepository professorRepository) {
        this.turmaRepository = turmaRepository;
        this.professorRepository = professorRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("turmas", turmaRepository.findAll(Sort.by("nome")));
        return "turmas/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("turma", new Turma());
        model.addAttribute("professores", professorRepository.findAll(Sort.by("nome")));
        return "turmas/form";
    }

    @PostMapping
    public String salvar(@ModelAttribute Turma turma,
                         @RequestParam(required = false) Long professorId,
                         RedirectAttributes ra) {
        if (professorId != null) {
            turma.setProfessor(professorRepository.findById(professorId).orElse(null));
        }
        turmaRepository.save(turma);
        ra.addFlashAttribute("sucesso", "Turma " + turma.getNome() + " cadastrada com sucesso!");
        return "redirect:/turmas";
    }
}
