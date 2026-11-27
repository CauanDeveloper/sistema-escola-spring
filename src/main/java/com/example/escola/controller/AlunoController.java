package com.example.escola.controller;

import com.example.escola.model.Aluno;
import com.example.escola.repository.AlunoRepository;
import com.example.escola.repository.TurmaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/alunos")
public class AlunoController {

    private final AlunoRepository alunoRepository;
    private final TurmaRepository turmaRepository;

    public AlunoController(AlunoRepository alunoRepository, TurmaRepository turmaRepository) {
        this.alunoRepository = alunoRepository;
        this.turmaRepository = turmaRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("alunos", alunoRepository.findAll(Sort.by("nome")));
        return "alunos/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("aluno", new Aluno());
        model.addAttribute("turmas", turmaRepository.findAll(Sort.by("nome")));
        return "alunos/form";
    }

    @PostMapping
    public String salvar(@ModelAttribute Aluno aluno,
                         @RequestParam(required = false) Long turmaId,
                         RedirectAttributes ra) {
        if (turmaId != null) {
            aluno.setTurma(turmaRepository.findById(turmaId).orElse(null));
        }
        alunoRepository.save(aluno);
        ra.addFlashAttribute("sucesso", "Aluno " + aluno.getNome() + " cadastrado com sucesso!");
        return "redirect:/alunos";
    }
}
