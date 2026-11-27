package com.example.escola.controller;

import com.example.escola.model.Aluno;
import com.example.escola.model.Turma;
import com.example.escola.repository.AlunoRepository;
import com.example.escola.repository.ProfessorRepository;
import com.example.escola.repository.TurmaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/turmas")
public class TurmaController {

    private final TurmaRepository turmaRepository;
    private final ProfessorRepository professorRepository;
    private final AlunoRepository alunoRepository;

    public TurmaController(TurmaRepository turmaRepository,
                           ProfessorRepository professorRepository,
                           AlunoRepository alunoRepository) {
        this.turmaRepository = turmaRepository;
        this.professorRepository = professorRepository;
        this.alunoRepository = alunoRepository;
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

    // ---------- PÁGINA DA TURMA (alunos da turma) ----------

    @GetMapping("/{id}")
    public String detalhe(@PathVariable Long id, Model model, RedirectAttributes ra) {
        Turma turma = turmaRepository.findById(id).orElse(null);
        if (turma == null) {
            ra.addFlashAttribute("erro", "Turma não encontrada.");
            return "redirect:/turmas";
        }

        List<Aluno> alunosDaTurma = alunoRepository.findByTurmaOrderByNomeAsc(turma);

        // Alunos que podem ser adicionados: todos que não estão nesta turma
        List<Aluno> disponiveis = alunoRepository.findAll(Sort.by("nome")).stream()
                .filter(a -> a.getTurma() == null || !a.getTurma().getId().equals(turma.getId()))
                .toList();

        model.addAttribute("turma", turma);
        model.addAttribute("alunosDaTurma", alunosDaTurma);
        model.addAttribute("alunosDisponiveis", disponiveis);
        return "turmas/detalhe";
    }

    // ---------- EDITAR (nome, turno e professor) ----------

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes ra) {
        Turma turma = turmaRepository.findById(id).orElse(null);
        if (turma == null) {
            ra.addFlashAttribute("erro", "Turma não encontrada.");
            return "redirect:/turmas";
        }
        model.addAttribute("turma", turma);
        model.addAttribute("professores", professorRepository.findAll(Sort.by("nome")));
        return "turmas/form";
    }

    @PostMapping("/{id}")
    public String atualizar(@PathVariable Long id,
                            @RequestParam String nome,
                            @RequestParam(required = false) String turno,
                            @RequestParam(required = false) Long professorId,
                            RedirectAttributes ra) {
        Turma turma = turmaRepository.findById(id).orElse(null);
        if (turma == null) {
            ra.addFlashAttribute("erro", "Turma não encontrada.");
            return "redirect:/turmas";
        }
        turma.setNome(nome);
        turma.setTurno(turno);
        turma.setProfessor(professorId != null ? professorRepository.findById(professorId).orElse(null) : null);
        turmaRepository.save(turma);
        ra.addFlashAttribute("sucesso", "Turma " + turma.getNome() + " atualizada com sucesso!");
        return "redirect:/turmas/" + id;
    }

    // ---------- ADICIONAR / REMOVER ALUNO DA TURMA ----------

    @PostMapping("/{id}/alunos")
    public String adicionarAluno(@PathVariable Long id,
                                 @RequestParam(required = false) Long alunoId,
                                 RedirectAttributes ra) {
        Turma turma = turmaRepository.findById(id).orElse(null);
        if (turma == null) {
            ra.addFlashAttribute("erro", "Turma não encontrada.");
            return "redirect:/turmas";
        }
        Aluno aluno = alunoId != null ? alunoRepository.findById(alunoId).orElse(null) : null;
        if (aluno == null) {
            ra.addFlashAttribute("erro", "Escolha um aluno para adicionar.");
            return "redirect:/turmas/" + id;
        }

        String turmaAnterior = aluno.getTurma() != null ? aluno.getTurma().getNome() : null;
        aluno.setTurma(turma);
        alunoRepository.save(aluno);

        if (turmaAnterior != null) {
            ra.addFlashAttribute("sucesso", aluno.getNome() + " foi transferido da turma " + turmaAnterior + " para esta turma!");
        } else {
            ra.addFlashAttribute("sucesso", aluno.getNome() + " foi adicionado à turma!");
        }
        return "redirect:/turmas/" + id;
    }

    @PostMapping("/{id}/alunos/{alunoId}/remover")
    public String removerAluno(@PathVariable Long id, @PathVariable Long alunoId, RedirectAttributes ra) {
        Aluno aluno = alunoRepository.findById(alunoId).orElse(null);
        if (aluno != null && aluno.getTurma() != null && aluno.getTurma().getId().equals(id)) {
            aluno.setTurma(null);
            alunoRepository.save(aluno);
            ra.addFlashAttribute("sucesso", aluno.getNome() + " foi removido da turma.");
        }
        return "redirect:/turmas/" + id;
    }

    // ---------- EXCLUIR ----------

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes ra) {
        Turma turma = turmaRepository.findById(id).orElse(null);
        if (turma == null) {
            ra.addFlashAttribute("erro", "Turma não encontrada.");
            return "redirect:/turmas";
        }

        // Os alunos da turma ficam "sem turma" (não são apagados)
        List<Aluno> alunos = alunoRepository.findByTurmaOrderByNomeAsc(turma);
        for (Aluno aluno : alunos) {
            aluno.setTurma(null);
            alunoRepository.save(aluno);
        }

        turmaRepository.delete(turma);
        ra.addFlashAttribute("sucesso", "Turma " + turma.getNome() + " excluída."
                + (alunos.isEmpty() ? "" : " " + alunos.size() + " aluno(s) ficaram sem turma."));
        return "redirect:/turmas";
    }
}
