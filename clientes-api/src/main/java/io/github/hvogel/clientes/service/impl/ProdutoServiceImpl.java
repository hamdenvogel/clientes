package io.github.hvogel.clientes.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import io.github.hvogel.clientes.criteria.SearchCriteria;
import io.github.hvogel.clientes.enums.SearchOperation;
import io.github.hvogel.clientes.model.entity.Produto;
import io.github.hvogel.clientes.model.repository.ProdutoImagemRepository;
import io.github.hvogel.clientes.model.repository.ProdutosRepository;
import io.github.hvogel.clientes.model.specification.ProdutoSpecification;
import io.github.hvogel.clientes.service.ProdutoService;

@Service
public class ProdutoServiceImpl implements ProdutoService {

	private final ProdutosRepository repository;
	private final ProdutoImagemRepository produtoImagemRepository;

	public ProdutoServiceImpl(ProdutosRepository repository, ProdutoImagemRepository produtoImagemRepository) {
		super();
		this.repository = repository;
		this.produtoImagemRepository = produtoImagemRepository;
	}

	@Override
	@Transactional
	public Produto salvar(Produto produto) {
		validar(produto);
		normalizarEstoque(produto);
		return repository.save(produto);
	}

	@Override
	@Transactional
	public Produto atualizar(Produto produto) {
		Objects.requireNonNull(produto.getId());
		validarAtualizacao(produto);
		normalizarEstoque(produto);
		return repository.save(produto);
	}

	@Override
	@Transactional
	public void deletar(Produto produto) {
		produtoImagemRepository.deleteByProdutoId(produto.getId());
		repository.delete(produto);
	}

	@Override
	public Optional<Produto> obterPorId(Integer id) {
		return repository.findById(id);
	}

	@Override
	public Page<Produto> obterPorId(Integer id, Pageable pageable) {
		return repository.findByIdProduto(id, pageable);
	}

	@Override
	public List<Produto> obterTodos() {
		return repository.findAllByOrderByDescricaoAsc();
	}

	@Override
	public void validar(Produto produto) {
		String descricaoNormalizada = capitalizarDescricao(produto.getDescricao());
		produto.setDescricao(descricaoNormalizada);
		Optional<Produto> descricaoExistente = repository.findByDescricao(produto.getDescricao().trim());
		if (descricaoExistente.isPresent()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Descrição do produto já cadastrada.");
		}
	}

	@Override
	public void validarAtualizacao(Produto produto) {
		String descricaoNormalizada = capitalizarDescricao(produto.getDescricao());
		produto.setDescricao(descricaoNormalizada);

		Optional<Produto> descricaoExistente = repository.findByDescricaoAndIdNot(produto.getDescricao(),
				produto.getId());
		if (descricaoExistente.isPresent()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Descrição já cadastrada para outro produto.");
		}
	}

	@Override
	public Page<Produto> recuperarTodos(Pageable pageable) {
		return repository.findAll(pageable);
	}

	@Override
	public Page<Produto> pesquisarPelaDescricao(String descricao, Pageable pageable) {
		return repository.findByDescricaoContainsAllIgnoreCase(descricao, pageable);
	}

	@Override
	public Page<Produto> pesquisar(String descricao, String categoria, Pageable pageable) {
		return pesquisar(descricao, categoria, null, null, null, pageable);
	}

	@Override
	public Page<Produto> pesquisar(String descricao, String categoria, String sabor, String tamanho, Boolean lancamento,
			Pageable pageable) {
		List<SearchCriteria> criteria = new ArrayList<>();
		if (descricao != null && !descricao.isBlank()) {
			criteria.add(new SearchCriteria("descricao", descricao.trim(), SearchOperation.LIKE));
		}
		if (categoria != null && !categoria.isBlank()) {
			criteria.add(new SearchCriteria("categoria", categoria.trim(), SearchOperation.LIKE));
		}
		if (sabor != null && !sabor.isBlank()) {
			criteria.add(new SearchCriteria("sabor", sabor.trim(), SearchOperation.LIKE));
		}
		if (tamanho != null && !tamanho.isBlank()) {
			criteria.add(new SearchCriteria("tamanho", tamanho.trim(), SearchOperation.LIKE));
		}
		if (lancamento != null) {
			criteria.add(new SearchCriteria("lancamento", lancamento, SearchOperation.EQUAL));
		}
		if (criteria.isEmpty()) {
			return repository.findAll(pageable);
		}
		return executaCriteria(criteria, pageable);
	}

	@Override
	public Page<Produto> executaCriteria(List<SearchCriteria> searchCriteria, Pageable pageable) {
		ProdutoSpecification produtoSpecification = new ProdutoSpecification();
		searchCriteria.stream().map(searchCriteriaValue -> new SearchCriteria(searchCriteriaValue.getKey(),
				searchCriteriaValue.getValue(), searchCriteriaValue.getOperation())).forEach(produtoSpecification::add);
		return repository.findAll(produtoSpecification, pageable);
	}

	private String capitalizarDescricao(String descricao) {
		if (descricao == null || descricao.isBlank()) {
			return descricao;
		}
		String trimada = descricao.trim();
		return trimada.substring(0, 1).toUpperCase() + trimada.substring(1).toLowerCase();
	}

	private void normalizarEstoque(Produto produto) {
		if (produto.getEstoque() == null) {
			produto.setEstoque(0);
		}
	}

}
