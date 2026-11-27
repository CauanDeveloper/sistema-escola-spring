package com.example.escola.repository;

import com.example.escola.model.Aluno;
import com.example.escola.model.Turma;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlunoRepository extends JpaRepository<Aluno, Long> {

    // Usado no dashboard: os 5 últimos alunos cadastrados
    List<Aluno> findTop5ByOrderByIdDesc();

    // Alunos de uma turma, em ordem alfabética
    List<Aluno> findByTurmaOrderByNomeAsc(Turma turma);
}
