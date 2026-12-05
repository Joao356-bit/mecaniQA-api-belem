package br.com.mecaniQA.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.com.mecaniQA.model.CategoriaPeca;
import br.com.mecaniQA.model.Peca;

/**
 * Repositorio Spring Data JPA de Peca: o CRUD vem do JpaRepository e as consultas
 * especificas sao derived queries (o Spring gera o SQL a partir do nome do metodo).
 */
@Repository
public interface PecaRepository extends JpaRepository<Peca, Long> {

    List<Peca> findAllByOrderByCodigoAsc();

    List<Peca> findByCategoriaOrderByCodigoAsc(CategoriaPeca categoria);

    boolean existsByCodigoBarras(String codigoBarras);

    boolean existsByCodigoBarrasAndCodigoNot(String codigoBarras, Long codigo);
}
