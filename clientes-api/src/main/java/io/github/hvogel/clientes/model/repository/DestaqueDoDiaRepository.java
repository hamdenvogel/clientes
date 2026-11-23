package io.github.hvogel.clientes.model.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.hvogel.clientes.model.entity.DestaqueDoDia;

public interface DestaqueDoDiaRepository extends JpaRepository<DestaqueDoDia, Integer> {

	List<DestaqueDoDia> findByDataDestaqueOrderByOrdemAsc(LocalDate data);

	List<DestaqueDoDia> findByDataDestaqueAndAtivoTrueOrderByOrdemAsc(LocalDate data);

	List<DestaqueDoDia> findAllByOrderByDataDestaqueDescOrdemAsc();

	boolean existsByDataDestaqueAndOrdem(LocalDate data, Integer ordem);

	boolean existsByDataDestaqueAndOrdemAndIdNot(LocalDate data, Integer ordem, Integer id);

	long countByDataDestaque(LocalDate data);
}
