package io.github.hvogel.clientes.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import io.github.hvogel.clientes.model.entity.DestaqueDoDia;

public interface DestaqueDoDiaService {

	DestaqueDoDia salvar(DestaqueDoDia destaque);

	DestaqueDoDia atualizar(DestaqueDoDia destaque);

	void deletar(DestaqueDoDia destaque);

	Optional<DestaqueDoDia> obterPorId(Integer id);

	List<DestaqueDoDia> obterTodos();

	List<DestaqueDoDia> obterPorData(LocalDate data);

	List<DestaqueDoDia> obterAtivosDeHoje();

	void validar(DestaqueDoDia destaque);
}
