package io.github.hvogel.clientes.model.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import io.github.hvogel.clientes.model.entity.ProdutoImagem;

public interface ProdutoImagemRepository extends JpaRepository<ProdutoImagem, Integer> {

	List<ProdutoImagem> findByProdutoIdOrderByOrdemAscIdAsc(Integer produtoId);

	Optional<ProdutoImagem> findFirstByProdutoIdAndPrincipalTrue(Integer produtoId);

	Optional<ProdutoImagem> findByIdAndProdutoId(Integer id, Integer produtoId);

	long countByProdutoId(Integer produtoId);

	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("update ProdutoImagem p set p.principal = false where p.produto.id = :produtoId")
	void limparPrincipal(@Param("produtoId") Integer produtoId);

	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("delete from ProdutoImagem p where p.produto.id = :produtoId")
	void deleteByProdutoId(@Param("produtoId") Integer produtoId);
}
