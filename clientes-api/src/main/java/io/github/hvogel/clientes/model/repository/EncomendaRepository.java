package io.github.hvogel.clientes.model.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import io.github.hvogel.clientes.model.entity.Encomenda;

public interface EncomendaRepository extends JpaRepository<Encomenda, Integer> {

	List<Encomenda> findByClienteIdOrderByDataEncomendaDesc(Integer clienteId);

	List<Encomenda> findAllByOrderByDataEncomendaDesc();

	@Query("""
			select c.id,
			       c.nome,
			       c.cpf,
			       count(e.id),
			       coalesce(sum(e.total), 0),
			       min(e.dataEncomenda),
			       max(e.dataEncomenda)
			  from Encomenda e
			  join e.cliente c
			 where e.dataEncomenda >= :inicio
			   and e.dataEncomenda < :fim
			   and e.status <> io.github.hvogel.clientes.enums.StatusEncomenda.CANCELADA
			 group by c.id, c.nome, c.cpf
			 order by sum(e.total) desc, count(e.id) desc
			""")
	List<Object[]> agregadosClientesCompras(@Param("inicio") LocalDateTime inicio,
			@Param("fim") LocalDateTime fim);

	@Query(value = """
			select to_char(e.data_encomenda, 'YYYY-MM-DD') as periodo,
			       count(e.id) as pedidos,
			       coalesce(sum(e.total), 0) as faturamento
			  from meusservicos.encomenda e
			 where e.data_encomenda >= :inicio
			   and e.data_encomenda < :fim
			   and e.status <> 'CANCELADA'
			 group by to_char(e.data_encomenda, 'YYYY-MM-DD')
			 order by periodo
			""", nativeQuery = true)
	List<Object[]> serieTemporalDiaria(@Param("inicio") LocalDateTime inicio,
			@Param("fim") LocalDateTime fim);

	@Query(value = """
			select to_char(e.data_encomenda, 'YYYY-MM') as periodo,
			       count(e.id) as pedidos,
			       coalesce(sum(e.total), 0) as faturamento
			  from meusservicos.encomenda e
			 where e.data_encomenda >= :inicio
			   and e.data_encomenda < :fim
			   and e.status <> 'CANCELADA'
			 group by to_char(e.data_encomenda, 'YYYY-MM')
			 order by periodo
			""", nativeQuery = true)
	List<Object[]> serieTemporalMensal(@Param("inicio") LocalDateTime inicio,
			@Param("fim") LocalDateTime fim);
}
