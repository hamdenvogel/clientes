package io.github.hvogel.clientes.model.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.hvogel.clientes.model.entity.Cobranca;

public interface CobrancaRepository extends JpaRepository<Cobranca, Integer> {

	Optional<Cobranca> findByEncomendaId(Integer encomendaId);

	boolean existsByEncomendaId(Integer encomendaId);

	List<Cobranca> findByClienteIdOrderByCriadoEmDesc(Integer clienteId);

	List<Cobranca> findAllByOrderByCriadoEmDesc();
}
