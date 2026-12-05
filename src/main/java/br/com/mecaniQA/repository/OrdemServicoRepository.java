package br.com.mecaniQA.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.com.mecaniQA.model.OrdemServico;
import br.com.mecaniQA.model.StatusOrdemServico;

/**
 * Repositorio Spring Data JPA de OrdemServico.
 * As derived queries navegam pelos relacionamentos N:N (pecas e servicos).
 */
@Repository
public interface OrdemServicoRepository extends JpaRepository<OrdemServico, Long> {

    List<OrdemServico> findAllByOrderByCodigoAsc();

    List<OrdemServico> findByStatusOrderByCodigoAsc(StatusOrdemServico status);

    boolean existsByPecas_Codigo(Long codigoPeca);

    boolean existsByServicos_Codigo(Long codigoServico);
}
