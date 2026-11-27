package com.example.escola.controller;

import com.example.escola.model.Professor;
import com.example.escola.model.Turma;
import com.example.escola.repository.ProfessorRepository;
import com.example.escola.repository.TurmaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/professores")
public class ProfessorController {

    private final ProfessorRepository professorRepository;
    private final TurmaRepository turmaRepository;

    public ProfessorController(ProfessorRepository professorRepository, TurmaRepository turmaRepository) {
        this.professorRepository = professorRepository;
        this.turmaRepository = turmaRepository;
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

    // ---------- EDITAR ----------

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes ra) {
        Professor professor = professorRepository.findById(id).orElse(null);
        if (professor == null) {
            ra.addFlashAttribute("erro", "Professor não encontrado.");
            return "redirect:/professores";
        }
        model.addAttribute("professor", professor);
        return "professores/form";
    }

    @PostMapping("/{id}")
    public String atualizar(@PathVariable Long id,
                            @RequestParam String nome,
                            @RequestParam(required = false) String email,
                            @RequestParam(required = false) String disciplina,
                            RedirectAttributes ra) {
        Professor professor = professorRepository.findById(id).orElse(null);
        if (professor == null) {
            ra.addFlashAttribute("erro", "Professor não encontrado.");
            return "redirect:/professores";
        }
        professor.setNome(nome);
        professor.setEmail(email);
        professor.setDisciplina(disciplina);
        professorRepository.save(professor);
        ra.addFlashAttribute("sucesso", "Professor(a) " + professor.getNome() + " atualizado(a) com sucesso!");
        return "redirect:/professores";
    }

    // ---------- EXCLUIR ----------

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes ra) {
        Professor professor = professorRepository.findById(id).orElse(null);
        if (professor == null) {
            ra.addFlashAttribute("erro", "Professor não encontrado.");
            return "redirect:/professores";
        }

        // As turmas desse professor ficam "sem professor" (não são apagadas)
        List<Turma> turmas = turmaRepository.findByProfessor(professor);
        for (Turma turma : turmas) {
            turma.setProfessor(null);
            turmaRepository.save(turma);
        }

        professorRepository.delete(professor);
        ra.addFlashAttribute("sucesso", "Professor(a) " + professor.getNome() + " excluído(a)."
                + (turmas.isEmpty() ? "" : " " + turmas.size() + " turma(s) ficaram sem professor."));
        return "redirect:/professores";
    }
}
