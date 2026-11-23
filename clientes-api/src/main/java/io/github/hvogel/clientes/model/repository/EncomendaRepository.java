package io.github.hvogel.clientes.model.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.hvogel.clientes.model.entity.Encomenda;

public interface EncomendaRepository extends JpaRepository<Encomenda, Integer> {

	List<Encomenda> findByClienteIdOrderByDataEncomendaDesc(Integer clienteId);

	List<Encomenda> findAllByOrderByDataEncomendaDesc();
}
