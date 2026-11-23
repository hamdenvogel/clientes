package io.github.hvogel.clientes.model.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.hvogel.clientes.model.entity.Brinde;

public interface BrindeRepository extends JpaRepository<Brinde, Integer> {

	List<Brinde> findAllByOrderByNomeAsc();

	List<Brinde> findByAtivoTrueOrderByNomeAsc();

	long countByAtivoTrue();
}
