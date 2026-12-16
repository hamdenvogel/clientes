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

import io.github.hvogel.clientes.enums.StatusCobranca;
import io.github.hvogel.clientes.enums.StatusEncomenda;
import io.github.hvogel.clientes.enums.StatusEntrega;
import io.github.hvogel.clientes.model.entity.Brinde;
import io.github.hvogel.clientes.model.entity.Cliente;
import io.github.hvogel.clientes.model.entity.Cobranca;
import io.github.hvogel.clientes.model.entity.Encomenda;
import io.github.hvogel.clientes.model.entity.EncomendaBrinde;
import io.github.hvogel.clientes.model.entity.Entrega;
import io.github.hvogel.clientes.model.entity.ItemEncomenda;
import io.github.hvogel.clientes.model.entity.Produto;
import io.github.hvogel.clientes.model.repository.BrindeRepository;
import io.github.hvogel.clientes.model.repository.ClienteRepository;
import io.github.hvogel.clientes.model.repository.CobrancaRepository;
import io.github.hvogel.clientes.model.repository.EncomendaRepository;
import io.github.hvogel.clientes.model.repository.EntregaRepository;
import io.github.hvogel.clientes.model.repository.ProdutosRepository;
import io.github.hvogel.clientes.rest.dto.EncomendaBrindeDTO;
import io.github.hvogel.clientes.rest.dto.EncomendaCancelamentoDTO;
import io.github.hvogel.clientes.rest.dto.EncomendaDTO;
import io.github.hvogel.clientes.rest.dto.InfoResponseDTO;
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
	private final CobrancaRepository cobrancaRepository;
	private final EnderecoClienteValidator enderecoClienteValidator;

	public EncomendaServiceImpl(EncomendaRepository repository, ClienteRepository clienteRepository,
			ProdutosRepository produtosRepository, BrindeRepository brindeRepository,
			EntregaRepository entregaRepository, CobrancaRepository cobrancaRepository,
			EnderecoClienteValidator enderecoClienteValidator) {
		this.repository = repository;
		this.clienteRepository = clienteRepository;
		this.produtosRepository = produtosRepository;
		this.brindeRepository = brindeRepository;
		this.entregaRepository = entregaRepository;
		this.cobrancaRepository = cobrancaRepository;
		this.enderecoClienteValidator = enderecoClienteValidator;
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

	@Override
	@Transactional
	public EncomendaCancelamentoDTO cancelar(Integer id, String motivo) {
		Encomenda encomenda = repository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, Messages.ENCOMENDA_NAO_ENCONTRADA));

		if (encomenda.getStatus() == StatusEncomenda.CANCELADA) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Esta encomenda já está cancelada.");
		}
		if (encomenda.getStatus() == StatusEncomenda.ENTREGUE) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Não é possível cancelar uma encomenda já entregue.");
		}

		Optional<Entrega> entregaOpt = entregaRepository.findByEncomendaId(id);
		if (entregaOpt.isPresent()) {
			StatusEntrega st = entregaOpt.get().getStatus();
			if (st == StatusEntrega.RETIRADA || st == StatusEntrega.ENTREGUE) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
						"Não é possível cancelar: o pedido já foi retirado/entregue ao cliente.");
			}
		}

		boolean cobrancaCancelada = false;
		boolean pagamentoEstornado = false;
		Optional<Cobranca> cobrancaOpt = cobrancaRepository.findByEncomendaId(id);
		if (cobrancaOpt.isPresent()) {
			Cobranca cobranca = cobrancaOpt.get();
			if (cobranca.getStatus() != StatusCobranca.CANCELADA) {
				boolean estavaPaga = cobranca.getStatus() == StatusCobranca.PAGA;
				cobranca.setStatus(StatusCobranca.CANCELADA);
				if (estavaPaga) {
					pagamentoEstornado = true;
					cobranca.setPagoEm(null);
					String obsEstorno = "Estorno (modo desenvolvimento) — cancelamento da encomenda #" + id;
					if (motivo != null && !motivo.isBlank()) {
						obsEstorno += " · Motivo: " + motivo.trim();
					}
					String obsAtual = cobranca.getObservacao();
					cobranca.setObservacao(obsAtual == null || obsAtual.isBlank()
							? obsEstorno
							: obsAtual + " | " + obsEstorno);
				}
				cobrancaRepository.save(cobranca);
				cobrancaCancelada = true;
			}
		}

		boolean entregaCancelada = false;
		if (entregaOpt.isPresent()) {
			Entrega entrega = entregaOpt.get();
			if (entrega.getStatus() != StatusEntrega.CANCELADA) {
				entrega.setStatus(StatusEntrega.CANCELADA);
				entregaRepository.save(entrega);
				entregaCancelada = true;
			}
		}

		devolverEstoqueBrindes(encomenda);

		encomenda.setStatus(StatusEncomenda.CANCELADA);
		String motivoTrim = motivo != null ? motivo.trim() : "";
		if (!motivoTrim.isEmpty()) {
			String obs = encomenda.getObservacao();
			String marca = "Cancelada: " + motivoTrim;
			encomenda.setObservacao(obs == null || obs.isBlank() ? marca : obs + " | " + marca);
		}
		Encomenda salva = repository.save(encomenda);

		String mensagem;
		if (pagamentoEstornado) {
			mensagem = "Encomenda cancelada e pagamento estornado (modo desenvolvimento).";
		} else if (cobrancaCancelada) {
			mensagem = "Encomenda e cobrança canceladas.";
		} else {
			mensagem = "Encomenda cancelada.";
		}

		EncomendaCancelamentoDTO dto = new EncomendaCancelamentoDTO();
		dto.setEncomenda(new EncomendaDTO(salva));
		dto.setCobrancaCancelada(cobrancaCancelada);
		dto.setPagamentoEstornado(pagamentoEstornado);
		dto.setEntregaCancelada(entregaCancelada);
		dto.setMensagem(mensagem);
		dto.setInfoResponseDTO(InfoResponseDTO.builder()
				.withMensagem(mensagem)
				.withTitulo(Messages.MSG_INFORMACAO)
				.build());
		return dto;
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
		enderecoClienteValidator.validarOuFalhar(cliente);
		encomenda.setCliente(cliente);
		encomenda.setDataRetirada(dto.getDataRetirada());
		encomenda.setObservacao(dto.getObservacao());
		encomenda.setStatus(dto.getStatus() != null ? dto.getStatus() : StatusEncomenda.ABERTA);
		encomenda.setDescontoValor(normalizarValorDesconto(dto.getDescontoValor()));
		encomenda.setDescontoTipo(normalizarTipoDesconto(dto.getDescontoTipo()));
		if (dto.getDataEncomenda() != null) {
			encomenda.setDataEncomenda(dto.getDataEncomenda());
		}
	}

	private void aplicarItens(Encomenda encomenda, List<ItemEncomendaDTO> itensDto) {
		if (itensDto == null || itensDto.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe ao menos um item na encomenda.");
		}

		List<ItemEncomenda> novos = new ArrayList<>();
		BigDecimal subtotalItens = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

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

			String tipoItem = normalizarTipoDesconto(itemDto.getDescontoTipo());
			BigDecimal valorItem = normalizarValorDesconto(itemDto.getDescontoValor());
			if ("PERCENTUAL".equals(tipoItem) && valorItem.compareTo(BigDecimal.valueOf(100)) > 0) {
				valorItem = BigDecimal.valueOf(100);
			}

			ItemEncomenda item = new ItemEncomenda();
			item.setEncomenda(encomenda);
			item.setProduto(produto);
			item.setQuantidade(itemDto.getQuantidade());
			item.setPrecoUnitario(preco);
			item.setDescontoTipo(tipoItem);
			item.setDescontoValor(valorItem);
			novos.add(item);

			BigDecimal bruto = preco.multiply(BigDecimal.valueOf(itemDto.getQuantidade()))
					.setScale(2, RoundingMode.HALF_UP);
			BigDecimal descItem = EncomendaDTO.calcularDesconto(bruto, valorItem, tipoItem);
			subtotalItens = subtotalItens.add(bruto.subtract(descItem)).setScale(2, RoundingMode.HALF_UP);
		}

		encomenda.getItens().clear();
		encomenda.getItens().addAll(novos);

		String tipoCarrinho = normalizarTipoDesconto(encomenda.getDescontoTipo());
		BigDecimal valorCarrinho = normalizarValorDesconto(encomenda.getDescontoValor());
		if ("PERCENTUAL".equals(tipoCarrinho) && valorCarrinho.compareTo(BigDecimal.valueOf(100)) > 0) {
			valorCarrinho = BigDecimal.valueOf(100);
		}
		encomenda.setDescontoTipo(tipoCarrinho);
		encomenda.setDescontoValor(valorCarrinho);

		BigDecimal descCarrinho = EncomendaDTO.calcularDesconto(subtotalItens, valorCarrinho, tipoCarrinho);
		BigDecimal total = subtotalItens.subtract(descCarrinho).setScale(2, RoundingMode.HALF_UP);
		if (total.compareTo(BigDecimal.ZERO) < 0) {
			total = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
		}
		encomenda.setTotal(total);
	}

	private static String normalizarTipoDesconto(String tipo) {
		if (tipo != null && "PERCENTUAL".equalsIgnoreCase(tipo.trim())) {
			return "PERCENTUAL";
		}
		return "VALOR";
	}

	private static BigDecimal normalizarValorDesconto(BigDecimal valor) {
		if (valor == null || valor.compareTo(BigDecimal.ZERO) < 0) {
			return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
		}
		return valor.setScale(2, RoundingMode.HALF_UP);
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
