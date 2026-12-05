package br.com.mecaniQA.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.com.mecaniQA.model.Servico;

/**
 * Repositorio Spring Data JPA de Servico.
 */
@Repository
public interface ServicoRepository extends JpaRepository<Servico, Long> {

    List<Servico> findAllByOrderByCodigoAsc();

    List<Servico> findByNomeContainingIgnoreCaseOrderByCodigoAsc(String nome);
}
