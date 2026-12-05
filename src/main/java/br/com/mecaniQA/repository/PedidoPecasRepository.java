package br.com.mecaniQA.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import br.com.mecaniQA.model.PedidoPecas;
import br.com.mecaniQA.model.StatusPedidoPecas;

/**
 * Repositorio Spring Data JPA de PedidoPecas.
 */
@Repository
public interface PedidoPecasRepository extends JpaRepository<PedidoPecas, Long> {

    List<PedidoPecas> findAllByOrderByCodigoAsc();

    List<PedidoPecas> findByStatusOrderByCodigoAsc(StatusPedidoPecas status);

    /** JPQL: verifica se a peca aparece em algum item de pedido (relacionamento 1:N + N:1). */
    @Query("SELECT COUNT(i) > 0 FROM ItemPedidoPecas i WHERE i.peca.codigo = :codigoPeca")
    boolean existeItemComPeca(@Param("codigoPeca") Long codigoPeca);
}
