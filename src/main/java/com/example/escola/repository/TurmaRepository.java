package com.example.escola.repository;

import com.example.escola.model.Professor;
import com.example.escola.model.Turma;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TurmaRepository extends JpaRepository<Turma, Long> {

    // Turmas de um professor (usado ao excluir o professor)
    List<Turma> findByProfessor(Professor professor);
}
