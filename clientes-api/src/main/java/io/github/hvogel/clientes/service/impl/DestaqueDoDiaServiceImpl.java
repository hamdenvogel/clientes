package io.github.hvogel.clientes.service.impl;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import io.github.hvogel.clientes.model.entity.DestaqueDoDia;
import io.github.hvogel.clientes.model.entity.Produto;
import io.github.hvogel.clientes.model.repository.DestaqueDoDiaRepository;
import io.github.hvogel.clientes.model.repository.ProdutosRepository;
import io.github.hvogel.clientes.service.DestaqueDoDiaService;
import io.github.hvogel.clientes.util.Messages;

@Service
public class DestaqueDoDiaServiceImpl implements DestaqueDoDiaService {

	private static final ZoneId ZONE_BR = ZoneId.of("America/Sao_Paulo");
	private static final int MAX_POR_DATA = 3;

	private final DestaqueDoDiaRepository repository;
	private final ProdutosRepository produtosRepository;

	public DestaqueDoDiaServiceImpl(DestaqueDoDiaRepository repository, ProdutosRepository produtosRepository) {
		this.repository = repository;
		this.produtosRepository = produtosRepository;
	}

	@Override
	@Transactional
	public DestaqueDoDia salvar(DestaqueDoDia destaque) {
		validar(destaque);
		return repository.save(destaque);
	}

	@Override
	@Transactional
	public DestaqueDoDia atualizar(DestaqueDoDia destaque) {
		Objects.requireNonNull(destaque.getId());
		validar(destaque);
		return repository.save(destaque);
	}

	@Override
	@Transactional
	public void deletar(DestaqueDoDia destaque) {
		repository.delete(destaque);
	}

	@Override
	public Optional<DestaqueDoDia> obterPorId(Integer id) {
		return repository.findById(id);
	}

	@Override
	public List<DestaqueDoDia> obterTodos() {
		return repository.findAllByOrderByDataDestaqueDescOrdemAsc();
	}

	@Override
	public List<DestaqueDoDia> obterPorData(LocalDate data) {
		return repository.findByDataDestaqueOrderByOrdemAsc(data);
	}

	@Override
	public List<DestaqueDoDia> obterAtivosDeHoje() {
		return repository.findByDataDestaqueAndAtivoTrueOrderByOrdemAsc(LocalDate.now(ZONE_BR));
	}

	@Override
	public void validar(DestaqueDoDia destaque) {
		if (destaque.getDataDestaque() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Data do destaque é obrigatória.");
		}
		if (destaque.getOrdem() == null || destaque.getOrdem() < 1 || destaque.getOrdem() > MAX_POR_DATA) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ordem do destaque deve ser entre 1 e 3.");
		}
		if (destaque.getTitulo() == null || destaque.getTitulo().isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Título é obrigatório.");
		}
		if (destaque.getProduto() == null || destaque.getProduto().getId() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Produto é obrigatório.");
		}

		Produto produto = produtosRepository.findById(destaque.getProduto().getId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, Messages.PRODUTO_NAO_ENCONTRADO));
		destaque.setProduto(produto);

		if (destaque.getAtivo() == null) {
			destaque.setAtivo(Boolean.TRUE);
		}

		Integer id = destaque.getId();
		boolean ordemDuplicada = id == null
				? repository.existsByDataDestaqueAndOrdem(destaque.getDataDestaque(), destaque.getOrdem())
				: repository.existsByDataDestaqueAndOrdemAndIdNot(destaque.getDataDestaque(), destaque.getOrdem(), id);
		if (ordemDuplicada) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Já existe um destaque com esta ordem para a data informada.");
		}

		long totalNaData = repository.countByDataDestaque(destaque.getDataDestaque());
		if (id == null && totalNaData >= MAX_POR_DATA) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Já existem 3 destaques cadastrados para esta data.");
		}
	}
}
