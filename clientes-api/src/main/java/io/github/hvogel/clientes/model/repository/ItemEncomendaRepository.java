package io.github.hvogel.clientes.model.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import io.github.hvogel.clientes.model.entity.ItemEncomenda;

public interface ItemEncomendaRepository extends JpaRepository<ItemEncomenda, Integer> {

	@Query("""
			select p.id,
			       p.descricao,
			       p.categoria,
			       coalesce(sum(i.quantidade), 0),
			       coalesce(sum(i.precoUnitario * i.quantidade), 0),
			       count(distinct e.id)
			  from ItemEncomenda i
			  join i.encomenda e
			  join i.produto p
			 where e.dataEncomenda >= :inicio
			   and e.dataEncomenda < :fim
			   and e.status <> io.github.hvogel.clientes.enums.StatusEncomenda.CANCELADA
			 group by p.id, p.descricao, p.categoria
			 order by sum(i.quantidade) desc, sum(i.precoUnitario * i.quantidade) desc
			""")
	List<Object[]> agregadosProdutosVendidos(@Param("inicio") LocalDateTime inicio,
			@Param("fim") LocalDateTime fim);
}
