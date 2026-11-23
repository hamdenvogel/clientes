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

import io.github.hvogel.clientes.model.entity.PratoDoDia;
import io.github.hvogel.clientes.model.entity.Produto;
import io.github.hvogel.clientes.model.repository.PratoDoDiaRepository;
import io.github.hvogel.clientes.model.repository.ProdutosRepository;
import io.github.hvogel.clientes.service.PratoDoDiaService;

@Service
public class PratoDoDiaServiceImpl implements PratoDoDiaService {

	private static final ZoneId ZONE_BR = ZoneId.of("America/Sao_Paulo");
	private static final String CATEGORIA_BEBIDAS = "Bebidas";

	private final PratoDoDiaRepository repository;
	private final ProdutosRepository produtosRepository;

	public PratoDoDiaServiceImpl(PratoDoDiaRepository repository, ProdutosRepository produtosRepository) {
		this.repository = repository;
		this.produtosRepository = produtosRepository;
	}

	@Override
	@Transactional
	public PratoDoDia salvar(PratoDoDia pratoDoDia) {
		validar(pratoDoDia);
		return repository.save(pratoDoDia);
	}

	@Override
	@Transactional
	public PratoDoDia atualizar(PratoDoDia pratoDoDia) {
		return atualizar(pratoDoDia, false);
	}

	@Override
	@Transactional
	public PratoDoDia atualizar(PratoDoDia pratoDoDia, boolean sincronizarTextosComProduto) {
		Objects.requireNonNull(pratoDoDia.getId());
		validar(pratoDoDia);
		if (sincronizarTextosComProduto) {
			sincronizarTextosComProduto(pratoDoDia);
		}
		return repository.save(pratoDoDia);
	}

	/**
	 * Regenera título e descrição a partir do produto e do dia — evita “Sexta do pastel”
	 * quando o produto já foi trocado para outro item.
	 */
	void sincronizarTextosComProduto(PratoDoDia pratoDoDia) {
		Produto produto = pratoDoDia.getProduto();
		if (produto == null) {
			return;
		}
		String diaLabel = labelDiaSemana(pratoDoDia.getDiaSemana());
		String diaCurto = diaLabel.replace("-feira", "");
		String nome = produto.getDescricao() != null ? produto.getDescricao().trim() : "prato";
		pratoDoDia.setTitulo((diaCurto + " do " + nome).replaceAll("\\s+", " ").trim());
		if (produto.getSabor() != null && !produto.getSabor().isBlank()) {
			pratoDoDia.setDescricao(nome + " (" + produto.getSabor().trim() + ") — destaque do dia.");
		} else {
			pratoDoDia.setDescricao(nome + " — destaque do dia.");
		}
	}

	private static String labelDiaSemana(Integer dia) {
		if (dia == null) {
			return "Dia";
		}
		switch (dia) {
		case 1:
			return "Segunda-feira";
		case 2:
			return "Terça-feira";
		case 3:
			return "Quarta-feira";
		case 4:
			return "Quinta-feira";
		case 5:
			return "Sexta-feira";
		case 6:
			return "Sábado";
		case 7:
			return "Domingo";
		default:
			return "Dia";
		}
	}

	@Override
	@Transactional
	public void deletar(PratoDoDia pratoDoDia) {
		repository.delete(pratoDoDia);
	}

	@Override
	public Optional<PratoDoDia> obterPorId(Integer id) {
		return repository.findById(id);
	}

	@Override
	public List<PratoDoDia> obterTodos() {
		return repository.findAllByOrderByDiaSemanaAsc();
	}

	@Override
	public Optional<PratoDoDia> obterDeHoje() {
		int diaSemana = LocalDate.now(ZONE_BR).getDayOfWeek().getValue();
		return repository.findByDiaSemanaAndAtivoTrue(diaSemana);
	}

	@Override
	public void validar(PratoDoDia pratoDoDia) {
		if (pratoDoDia.getTitulo() != null) {
			pratoDoDia.setTitulo(pratoDoDia.getTitulo().trim());
		}
		if (pratoDoDia.getDescricao() != null) {
			pratoDoDia.setDescricao(pratoDoDia.getDescricao().trim());
		}
		if (pratoDoDia.getAtivo() == null) {
			pratoDoDia.setAtivo(Boolean.TRUE);
		}

		Integer dia = pratoDoDia.getDiaSemana();
		if (dia == null || dia < 1 || dia > 7) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dia da semana inválido.");
		}

		boolean diaDuplicado = pratoDoDia.getId() == null
				? repository.existsByDiaSemana(dia)
				: repository.existsByDiaSemanaAndIdNot(dia, pratoDoDia.getId());
		if (diaDuplicado) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Já existe um prato do dia cadastrado para este dia da semana.");
		}

		if (pratoDoDia.getProduto() == null || pratoDoDia.getProduto().getId() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Produto é obrigatório.");
		}

		Produto produto = produtosRepository.findById(pratoDoDia.getProduto().getId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Produto não encontrado."));

		if (produto.getCategoria() != null && CATEGORIA_BEBIDAS.equalsIgnoreCase(produto.getCategoria().trim())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Prato do dia deve ser comida — bebidas não são permitidas.");
		}

		pratoDoDia.setProduto(produto);
	}
}
