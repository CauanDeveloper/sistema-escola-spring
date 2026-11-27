package com.example.escola.controller;

import com.example.escola.model.Aluno;
import com.example.escola.model.Turma;
import com.example.escola.repository.AlunoRepository;
import com.example.escola.repository.TurmaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Objects;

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

    // ---------- EDITAR / TRANSFERIR DE TURMA ----------

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes ra) {
        Aluno aluno = alunoRepository.findById(id).orElse(null);
        if (aluno == null) {
            ra.addFlashAttribute("erro", "Aluno não encontrado.");
            return "redirect:/alunos";
        }
        model.addAttribute("aluno", aluno);
        model.addAttribute("turmas", turmaRepository.findAll(Sort.by("nome")));
        return "alunos/form";
    }

    @PostMapping("/{id}")
    public String atualizar(@PathVariable Long id,
                            @RequestParam String nome,
                            @RequestParam(required = false) String email,
                            @RequestParam(required = false) String matricula,
                            @RequestParam(required = false) Long turmaId,
                            RedirectAttributes ra) {
        Aluno aluno = alunoRepository.findById(id).orElse(null);
        if (aluno == null) {
            ra.addFlashAttribute("erro", "Aluno não encontrado.");
            return "redirect:/alunos";
        }

        Long turmaAntigaId = aluno.getTurma() != null ? aluno.getTurma().getId() : null;
        Turma novaTurma = turmaId != null ? turmaRepository.findById(turmaId).orElse(null) : null;

        aluno.setNome(nome);
        aluno.setEmail(email);
        aluno.setMatricula(matricula);
        aluno.setTurma(novaTurma);
        alunoRepository.save(aluno);

        // Mensagem diferente quando o aluno mudou de turma
        Long novaTurmaId = novaTurma != null ? novaTurma.getId() : null;
        if (!Objects.equals(turmaAntigaId, novaTurmaId)) {
            String destino = novaTurma != null ? "a turma " + novaTurma.getNome() : "nenhuma turma";
            ra.addFlashAttribute("sucesso", "Aluno " + aluno.getNome() + " transferido para " + destino + "!");
        } else {
            ra.addFlashAttribute("sucesso", "Aluno " + aluno.getNome() + " atualizado com sucesso!");
        }
        return "redirect:/alunos";
    }

    // ---------- EXCLUIR ----------

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes ra) {
        Aluno aluno = alunoRepository.findById(id).orElse(null);
        if (aluno == null) {
            ra.addFlashAttribute("erro", "Aluno não encontrado.");
            return "redirect:/alunos";
        }
        alunoRepository.delete(aluno);
        ra.addFlashAttribute("sucesso", "Aluno " + aluno.getNome() + " excluído.");
        return "redirect:/alunos";
    }
}
