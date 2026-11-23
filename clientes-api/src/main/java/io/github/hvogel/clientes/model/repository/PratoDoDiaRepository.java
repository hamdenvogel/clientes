package io.github.hvogel.clientes.model.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.hvogel.clientes.model.entity.PratoDoDia;

public interface PratoDoDiaRepository extends JpaRepository<PratoDoDia, Integer> {

	List<PratoDoDia> findAllByOrderByDiaSemanaAsc();

	Optional<PratoDoDia> findByDiaSemana(Integer diaSemana);

	Optional<PratoDoDia> findByDiaSemanaAndAtivoTrue(Integer diaSemana);

	boolean existsByDiaSemana(Integer diaSemana);

	boolean existsByDiaSemanaAndIdNot(Integer diaSemana, Integer id);
}
