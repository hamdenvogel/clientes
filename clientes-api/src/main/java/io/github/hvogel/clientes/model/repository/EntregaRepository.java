package io.github.hvogel.clientes.model.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.hvogel.clientes.model.entity.Entrega;

public interface EntregaRepository extends JpaRepository<Entrega, Integer> {

	Optional<Entrega> findByEncomendaId(Integer encomendaId);

	boolean existsByEncomendaId(Integer encomendaId);

	List<Entrega> findByClienteIdOrderByCriadoEmDesc(Integer clienteId);

	List<Entrega> findAllByOrderByCriadoEmDesc();
}
