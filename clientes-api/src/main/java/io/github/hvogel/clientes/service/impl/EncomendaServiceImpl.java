package io.github.hvogel.clientes.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import io.github.hvogel.clientes.enums.StatusEncomenda;
import io.github.hvogel.clientes.model.entity.Brinde;
import io.github.hvogel.clientes.model.entity.Cliente;
import io.github.hvogel.clientes.model.entity.Encomenda;
import io.github.hvogel.clientes.model.entity.EncomendaBrinde;
import io.github.hvogel.clientes.model.entity.ItemEncomenda;
import io.github.hvogel.clientes.model.entity.Produto;
import io.github.hvogel.clientes.model.repository.BrindeRepository;
import io.github.hvogel.clientes.model.repository.ClienteRepository;
import io.github.hvogel.clientes.model.repository.EncomendaRepository;
import io.github.hvogel.clientes.model.repository.EntregaRepository;
import io.github.hvogel.clientes.model.repository.ProdutosRepository;
import io.github.hvogel.clientes.rest.dto.EncomendaBrindeDTO;
import io.github.hvogel.clientes.rest.dto.EncomendaDTO;
import io.github.hvogel.clientes.rest.dto.ItemEncomendaDTO;
import io.github.hvogel.clientes.service.EncomendaService;
import io.github.hvogel.clientes.util.Messages;

@Service
public class EncomendaServiceImpl implements EncomendaService {

	private final EncomendaRepository repository;
	private final ClienteRepository clienteRepository;
	private final ProdutosRepository produtosRepository;
	private final BrindeRepository brindeRepository;
	private final EntregaRepository entregaRepository;

	public EncomendaServiceImpl(EncomendaRepository repository, ClienteRepository clienteRepository,
			ProdutosRepository produtosRepository, BrindeRepository brindeRepository,
			EntregaRepository entregaRepository) {
		this.repository = repository;
		this.clienteRepository = clienteRepository;
		this.produtosRepository = produtosRepository;
		this.brindeRepository = brindeRepository;
		this.entregaRepository = entregaRepository;
	}

	@Override
	@Transactional
	public Encomenda salvar(EncomendaDTO dto) {
		if (dto.getStatus() == StatusEncomenda.FECHADA) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Para fechar a encomenda, defina o tipo de entrega (retirada na loja ou entrega no endereço).");
		}
		Encomenda encomenda = new Encomenda();
		aplicarCabecalho(encomenda, dto);
		aplicarItens(encomenda, dto.getItens());
		aplicarBrindes(encomenda, dto.getBrindes(), true);
		return repository.save(encomenda);
	}

	@Override
	@Transactional
	public Encomenda atualizar(Integer id, EncomendaDTO dto) {
		Encomenda encomenda = repository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, Messages.ENCOMENDA_NAO_ENCONTRADA));
		StatusEncomenda statusAnterior = encomenda.getStatus();
		aplicarCabecalho(encomenda, dto);
		aplicarItens(encomenda, dto.getItens());
		aplicarBrindes(encomenda, dto.getBrindes(), false);
		validarFechamentoComEntrega(statusAnterior, encomenda);
		return repository.save(encomenda);
	}

	@Override
	@Transactional
	public Encomenda atualizarStatus(Integer id, StatusEncomenda status) {
		if (status == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status da encomenda é obrigatório.");
		}
		Encomenda encomenda = repository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, Messages.ENCOMENDA_NAO_ENCONTRADA));
		StatusEncomenda statusAnterior = encomenda.getStatus();
		encomenda.setStatus(status);
		validarFechamentoComEntrega(statusAnterior, encomenda);
		return repository.save(encomenda);
	}

	/**
	 * FECHADA só é permitida após criar a entrega (POST /api/entregas/fechar-encomenda).
	 * Cobrança NÃO é mais gerada aqui.
	 */
	private void validarFechamentoComEntrega(StatusEncomenda statusAnterior, Encomenda encomenda) {
		if (encomenda.getStatus() == StatusEncomenda.FECHADA && statusAnterior != StatusEncomenda.FECHADA) {
			if (!entregaRepository.existsByEncomendaId(encomenda.getId())) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
						"Defina o tipo de entrega antes de fechar a encomenda (retirada na loja ou entrega no endereço).");
			}
		}
	}

	@Override
	@Transactional
	public void deletar(Encomenda encomenda) {
		devolverEstoqueBrindes(encomenda);
		repository.delete(encomenda);
	}

	@Override
	public Optional<Encomenda> obterPorId(Integer id) {
		return repository.findById(id);
	}

	@Override
	public List<Encomenda> obterTodos() {
		return repository.findAllByOrderByDataEncomendaDesc();
	}

	@Override
	public List<Encomenda> obterPorCliente(Integer clienteId) {
		return repository.findByClienteIdOrderByDataEncomendaDesc(clienteId);
	}

	@Override
	public List<Encomenda> obterMinhas(Long usuarioId) {
		Cliente cliente = clienteRepository.findByUsuarioId(usuarioId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						"Nenhum cliente vinculado a este usuário. Peça ao administrador para informar o ID do usuário no cadastro do cliente."));
		return repository.findByClienteIdOrderByDataEncomendaDesc(cliente.getId());
	}

	private void aplicarCabecalho(Encomenda encomenda, EncomendaDTO dto) {
		if (dto.getClienteId() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cliente é obrigatório.");
		}
		Cliente cliente = clienteRepository.findById(dto.getClienteId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, Messages.CLIENTE_NAO_ENCONTRADO));
		encomenda.setCliente(cliente);
		encomenda.setDataRetirada(dto.getDataRetirada());
		encomenda.setObservacao(dto.getObservacao());
		encomenda.setStatus(dto.getStatus() != null ? dto.getStatus() : StatusEncomenda.ABERTA);
		if (dto.getDataEncomenda() != null) {
			encomenda.setDataEncomenda(dto.getDataEncomenda());
		}
	}

	private void aplicarItens(Encomenda encomenda, List<ItemEncomendaDTO> itensDto) {
		if (itensDto == null || itensDto.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe ao menos um item na encomenda.");
		}

		List<ItemEncomenda> novos = new ArrayList<>();
		BigDecimal total = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

		for (ItemEncomendaDTO itemDto : itensDto) {
			if (itemDto.getProdutoId() == null) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Produto do item é obrigatório.");
			}
			if (itemDto.getQuantidade() == null || itemDto.getQuantidade() < 1) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantidade do item deve ser maior que zero.");
			}

			Produto produto = produtosRepository.findById(itemDto.getProdutoId())
					.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, Messages.PRODUTO_NAO_ENCONTRADO));

			BigDecimal preco = itemDto.getPrecoUnitario() != null
					? itemDto.getPrecoUnitario()
					: (produto.getPreco() != null ? produto.getPreco() : BigDecimal.ZERO);
			preco = preco.setScale(2, RoundingMode.HALF_UP);

			ItemEncomenda item = new ItemEncomenda();
			item.setEncomenda(encomenda);
			item.setProduto(produto);
			item.setQuantidade(itemDto.getQuantidade());
			item.setPrecoUnitario(preco);
			novos.add(item);

			total = total.add(preco.multiply(BigDecimal.valueOf(itemDto.getQuantidade())))
					.setScale(2, RoundingMode.HALF_UP);
		}

		encomenda.getItens().clear();
		encomenda.getItens().addAll(novos);
		encomenda.setTotal(total);
	}

	/**
	 * Brindes são grátis (não entram no total). Baixa estoque na associação ao pedido.
	 */
	private void aplicarBrindes(Encomenda encomenda, List<EncomendaBrindeDTO> brindesDto, boolean novoPedido) {
		if (!novoPedido) {
			devolverEstoqueBrindes(encomenda);
		}

		List<EncomendaBrinde> novos = new ArrayList<>();
		if (brindesDto != null) {
			for (EncomendaBrindeDTO itemDto : brindesDto) {
				if (itemDto.getBrindeId() == null) {
					throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Brinde do item é obrigatório.");
				}
				if (itemDto.getQuantidade() == null || itemDto.getQuantidade() < 1) {
					throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
							"Quantidade do brinde deve ser maior que zero.");
				}

				Brinde brinde = brindeRepository.findById(itemDto.getBrindeId())
						.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
								Messages.BRINDE_NAO_ENCONTRADO));

				if (!Boolean.TRUE.equals(brinde.getAtivo())) {
					throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
							"Brinde inativo: " + brinde.getNome());
				}
				int estoque = brinde.getEstoque() == null ? 0 : brinde.getEstoque();
				if (estoque < itemDto.getQuantidade()) {
					throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
							"Estoque insuficiente para o brinde \"" + brinde.getNome()
									+ "\" (disponível: " + estoque + ").");
				}

				brinde.setEstoque(estoque - itemDto.getQuantidade());
				brindeRepository.save(brinde);

				EncomendaBrinde item = new EncomendaBrinde();
				item.setEncomenda(encomenda);
				item.setBrinde(brinde);
				item.setQuantidade(itemDto.getQuantidade());
				novos.add(item);
			}
		}

		encomenda.getBrindes().clear();
		encomenda.getBrindes().addAll(novos);
	}

	private void devolverEstoqueBrindes(Encomenda encomenda) {
		if (encomenda.getBrindes() == null || encomenda.getBrindes().isEmpty()) {
			return;
		}
		for (EncomendaBrinde item : encomenda.getBrindes()) {
			if (item.getBrinde() == null || item.getBrinde().getId() == null || item.getQuantidade() == null) {
				continue;
			}
			Brinde brinde = brindeRepository.findById(item.getBrinde().getId()).orElse(null);
			if (brinde == null) {
				continue;
			}
			int estoque = brinde.getEstoque() == null ? 0 : brinde.getEstoque();
			brinde.setEstoque(estoque + item.getQuantidade());
			brindeRepository.save(brinde);
		}
	}
}
