package com.example.escola.controller;

import com.example.escola.repository.AlunoRepository;
import com.example.escola.repository.ProfessorRepository;
import com.example.escola.repository.TurmaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final AlunoRepository alunoRepository;
    private final ProfessorRepository professorRepository;
    private final TurmaRepository turmaRepository;

    public DashboardController(AlunoRepository alunoRepository,
                               ProfessorRepository professorRepository,
                               TurmaRepository turmaRepository) {
        this.alunoRepository = alunoRepository;
        this.professorRepository = professorRepository;
        this.turmaRepository = turmaRepository;
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("totalAlunos", alunoRepository.count());
        model.addAttribute("totalProfessores", professorRepository.count());
        model.addAttribute("totalTurmas", turmaRepository.count());
        model.addAttribute("ultimosAlunos", alunoRepository.findTop5ByOrderByIdDesc());
        model.addAttribute("turmas", turmaRepository.findAll(Sort.by("nome")));
        return "dashboard";
    }
}
