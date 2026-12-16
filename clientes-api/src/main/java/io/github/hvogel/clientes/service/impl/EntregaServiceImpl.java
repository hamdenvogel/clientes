package io.github.hvogel.clientes.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import io.github.hvogel.clientes.config.IfoodShippingProperties;
import io.github.hvogel.clientes.enums.StatusCobranca;
import io.github.hvogel.clientes.enums.StatusEncomenda;
import io.github.hvogel.clientes.enums.StatusEntrega;
import io.github.hvogel.clientes.enums.TipoEntrega;
import io.github.hvogel.clientes.model.entity.Cliente;
import io.github.hvogel.clientes.model.entity.Cobranca;
import io.github.hvogel.clientes.model.entity.Encomenda;
import io.github.hvogel.clientes.model.entity.Entrega;
import io.github.hvogel.clientes.model.repository.EncomendaRepository;
import io.github.hvogel.clientes.model.repository.EntregaRepository;
import io.github.hvogel.clientes.service.CobrancaService;
import io.github.hvogel.clientes.service.EntregaService;
import io.github.hvogel.clientes.service.payment.FreteDevCalculator;
import io.github.hvogel.clientes.util.Messages;

@Service
public class EntregaServiceImpl implements EntregaService {

	private static final String[] PARCEIROS = {
			"Carlos Mendes", "Ana Paula Souza", "João Ribeiro", "Marina Costa", "Pedro Almeida"
	};
	private static final String[] VEICULOS = {
			"Moto Honda CG 160", "Moto Yamaha Factor", "Moto Honda Pop 110", "Moto Suzuki Yes"
	};

	private final EntregaRepository repository;
	private final EncomendaRepository encomendaRepository;
	private final CobrancaService cobrancaService;
	private final IfoodShippingProperties shippingProperties;
	private final EnderecoClienteValidator enderecoClienteValidator;

	public EntregaServiceImpl(EntregaRepository repository, EncomendaRepository encomendaRepository,
			CobrancaService cobrancaService, IfoodShippingProperties shippingProperties,
			EnderecoClienteValidator enderecoClienteValidator) {
		this.repository = repository;
		this.encomendaRepository = encomendaRepository;
		this.cobrancaService = cobrancaService;
		this.shippingProperties = shippingProperties;
		this.enderecoClienteValidator = enderecoClienteValidator;
	}

	@Override
	@Transactional
	public Entrega fecharEncomendaComEntrega(Integer encomendaId, TipoEntrega tipo) {
		if (encomendaId == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Encomenda é obrigatória.");
		}
		if (tipo == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo de entrega é obrigatório.");
		}

		Encomenda encomenda = encomendaRepository.findById(encomendaId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, Messages.ENCOMENDA_NAO_ENCONTRADA));

		if (encomenda.getStatus() == StatusEncomenda.CANCELADA) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não é possível fechar encomenda cancelada.");
		}
		if (encomenda.getStatus() == StatusEncomenda.FECHADA || repository.existsByEncomendaId(encomendaId)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"Esta encomenda já possui entrega definida / já está fechada.");
		}
		if (encomenda.getCliente() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Encomenda sem cliente associado.");
		}

		Cliente cliente = encomenda.getCliente();
		if (tipo == TipoEntrega.ENTREGA_ENDERECO) {
			enderecoClienteValidator.validarOuFalhar(cliente);
		}
		BigDecimal frete = FreteDevCalculator.calcular(tipo, cliente, shippingProperties);

		Entrega entrega = new Entrega();
		entrega.setEncomenda(encomenda);
		entrega.setCliente(cliente);
		entrega.setTipo(tipo);
		entrega.setFrete(frete);
		entrega.setEnderecoEntrega(FreteDevCalculator.montarEndereco(cliente));

		if (tipo == TipoEntrega.RETIRADA_LOJA) {
			entrega.setStatus(StatusEntrega.AGUARDANDO_RETIRADA);
			entrega.setObservacao("Retirada na loja.");
			entrega.setProgressoRota(BigDecimal.ZERO);
		} else {
			BigDecimal[] destino = FreteDevCalculator.coordenadasDestino(cliente, shippingProperties);
			BigDecimal[] loja = FreteDevCalculator.coordenadasLojaParaMapa(cliente, shippingProperties);
			int idx = ThreadLocalRandom.current().nextInt(PARCEIROS.length);
			entrega.setStatus(StatusEntrega.AGUARDANDO_PARCEIRO);
			entrega.setParceiroNome(PARCEIROS[idx]);
			entrega.setParceiroVeiculo(VEICULOS[idx % VEICULOS.length]);
			entrega.setLojaLat(loja[0]);
			entrega.setLojaLng(loja[1]);
			entrega.setDestinoLat(destino[0]);
			entrega.setDestinoLng(destino[1]);
			entrega.setAtualLat(loja[0].add(new BigDecimal("0.004")).setScale(7, RoundingMode.HALF_UP));
			entrega.setAtualLng(loja[1].subtract(new BigDecimal("0.003")).setScale(7, RoundingMode.HALF_UP));
			entrega.setProgressoRota(BigDecimal.ZERO);
			entrega.setObservacao("Entrega iFood — rastreio em andamento.");
		}

		entrega = repository.save(entrega);

		encomenda.setStatus(StatusEncomenda.FECHADA);
		encomendaRepository.save(encomenda);

		cobrancaService.gerarParaEncomendaFechada(encomenda, frete);
		return entrega;
	}

	@Override
	@Transactional
	public Optional<Entrega> obterPorId(Integer id) {
		return repository.findById(id).map(this::recalibrarCoordenadasSeNecessario);
	}

	@Override
	@Transactional
	public Optional<Entrega> obterPorEncomenda(Integer encomendaId) {
		return repository.findByEncomendaId(encomendaId).map(this::recalibrarCoordenadasSeNecessario);
	}

	@Override
	public List<Entrega> obterTodos() {
		return repository.findAllByOrderByCriadoEmDesc();
	}

	@Override
	@Transactional
	public Entrega avancarRastreio(Integer entregaId) {
		Entrega entrega = repository.findById(entregaId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, Messages.ENTREGA_NAO_ENCONTRADA));
		// Retirada na loja e entrega no endereço só avançam com cobrança PAGA.
		if (!cobrancaPagaDaEntrega(entrega)) {
			String msg = entrega.getTipo() == TipoEntrega.RETIRADA_LOJA
					? "Pagamento pendente — confirme a cobrança antes de confirmar a retirada."
					: "Pagamento pendente — confirme a cobrança antes de avançar a entrega.";
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, msg);
		}
		avancarUmPasso(entrega);
		return repository.save(entrega);
	}

	@Override
	@Transactional
	public Entrega sincronizarRastreio(Integer entregaId) {
		Entrega entrega = repository.findById(entregaId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, Messages.ENTREGA_NAO_ENCONTRADA));

		if (entrega.getTipo() != TipoEntrega.ENTREGA_ENDERECO) {
			return entrega;
		}
		if (entrega.getStatus() == StatusEntrega.ENTREGUE || entrega.getStatus() == StatusEntrega.CANCELADA) {
			return entrega;
		}
		// Sem pagamento confirmado o parceiro não sai — evita “entregue” com cobrança pendente.
		if (!cobrancaPagaDaEntrega(entrega)) {
			if (entrega.getObservacao() == null || !entrega.getObservacao().contains("Aguardando pagamento")) {
				entrega.setObservacao("Aguardando pagamento para liberar o parceiro iFood.");
				return repository.save(entrega);
			}
			return entrega;
		}

		LocalDateTime agora = LocalDateTime.now();
		LocalDateTime cursor = entrega.getAtualizadoEm() != null ? entrega.getAtualizadoEm() : entrega.getCriadoEm();
		if (cursor == null) {
			cursor = agora;
		}

		// Avança etapas com duração variável (não cronometrada fixa),
		// simulando espera/trânsito mais natural entre polls.
		int guard = 0;
		boolean mudou = false;
		while (guard++ < 8
				&& entrega.getStatus() != StatusEntrega.ENTREGUE
				&& entrega.getStatus() != StatusEntrega.CANCELADA) {
			int necessario = segundosParaProximoPasso(entrega);
			LocalDateTime liberadoEm = cursor.plusSeconds(necessario);
			if (liberadoEm.isAfter(agora)) {
				break;
			}
			StatusEntrega antes = entrega.getStatus();
			BigDecimal progAntes = nvl(entrega.getProgressoRota());
			avancarUmPasso(entrega);
			if (entrega.getStatus() == antes && nvl(entrega.getProgressoRota()).compareTo(progAntes) == 0) {
				break;
			}
			cursor = liberadoEm;
			mudou = true;
		}
		return mudou ? repository.save(entrega) : entrega;
	}

	/**
	 * Tempo (segundos) até o próximo avanço — varia por etapa e por
	 * (entrega + progresso), para não parecer relógio mecânico.
	 */
	private int segundosParaProximoPasso(Entrega entrega) {
		int min;
		int max;
		StatusEntrega status = entrega.getStatus();
		switch (status) {
		case AGUARDANDO_PARCEIRO:
			min = 6;
			max = 14; // achar parceiro demora de forma irregular
			break;
		case A_CAMINHO_LOJA:
			min = 3;
			max = 8;
			break;
		case NO_LOCAL:
			min = 7;
			max = 16; // retirada no balcão / fila
			break;
		case A_CAMINHO_CLIENTE:
			min = 3;
			max = 9;
			break;
		default:
			min = Math.max(3, shippingProperties.getIntervaloRastreioSegundos());
			max = min + 5;
			break;
		}
		int seed = Objects.hash(
				entrega.getId(),
				status != null ? status.name() : "x",
				nvl(entrega.getProgressoRota()).setScale(0, RoundingMode.DOWN).intValue());
		Random rnd = new Random(seed);
		return min + rnd.nextInt(Math.max(1, max - min + 1));
	}

	/**
	 * Entregas antigas podiam ter destino deslocado da loja SP.
	 * Recalibra para o CEP/cidade cadastrados e reposiciona a moto na rota.
	 */
	private Entrega recalibrarCoordenadasSeNecessario(Entrega entrega) {
		if (entrega == null || entrega.getTipo() != TipoEntrega.ENTREGA_ENDERECO) {
			return entrega;
		}
		Cliente cliente = entrega.getCliente();
		if (cliente == null) {
			return entrega;
		}
		BigDecimal[] destino = FreteDevCalculator.coordenadasDestino(cliente, shippingProperties);
		BigDecimal[] loja = FreteDevCalculator.coordenadasLojaParaMapa(cliente, shippingProperties);
		boolean mudou = !mesmoPonto(entrega.getDestinoLat(), entrega.getDestinoLng(), destino[0], destino[1])
				|| !mesmoPonto(entrega.getLojaLat(), entrega.getLojaLng(), loja[0], loja[1]);
		if (!mudou) {
			return entrega;
		}
		entrega.setDestinoLat(destino[0]);
		entrega.setDestinoLng(destino[1]);
		entrega.setLojaLat(loja[0]);
		entrega.setLojaLng(loja[1]);
		reposicionarMotoNaRota(entrega);
		entrega.setEnderecoEntrega(FreteDevCalculator.montarEndereco(cliente));
		return repository.save(entrega);
	}

	private boolean mesmoPonto(BigDecimal latA, BigDecimal lngA, BigDecimal latB, BigDecimal lngB) {
		if (latA == null || lngA == null || latB == null || lngB == null) {
			return false;
		}
		return latA.subtract(latB).abs().compareTo(new BigDecimal("0.008")) < 0
				&& lngA.subtract(lngB).abs().compareTo(new BigDecimal("0.008")) < 0;
	}

	private void reposicionarMotoNaRota(Entrega entrega) {
		StatusEntrega status = entrega.getStatus();
		if (status == StatusEntrega.ENTREGUE) {
			entrega.setAtualLat(entrega.getDestinoLat());
			entrega.setAtualLng(entrega.getDestinoLng());
			return;
		}
		if (status == StatusEntrega.NO_LOCAL || status == StatusEntrega.AGUARDANDO_PARCEIRO) {
			entrega.setAtualLat(entrega.getLojaLat());
			entrega.setAtualLng(entrega.getLojaLng());
			if (status == StatusEntrega.AGUARDANDO_PARCEIRO) {
				entrega.setAtualLat(entrega.getLojaLat().add(new BigDecimal("0.004")).setScale(7, RoundingMode.HALF_UP));
				entrega.setAtualLng(entrega.getLojaLng().subtract(new BigDecimal("0.003")).setScale(7, RoundingMode.HALF_UP));
			}
			return;
		}
		BigDecimal prog = nvl(entrega.getProgressoRota());
		if (status == StatusEntrega.A_CAMINHO_LOJA) {
			BigDecimal t = prog.divide(new BigDecimal("50.00"), 4, RoundingMode.HALF_UP).min(BigDecimal.ONE);
			BigDecimal startLat = entrega.getLojaLat().add(new BigDecimal("0.004"));
			BigDecimal startLng = entrega.getLojaLng().subtract(new BigDecimal("0.003"));
			entrega.setAtualLat(lerp(startLat, entrega.getLojaLat(), t));
			entrega.setAtualLng(lerp(startLng, entrega.getLojaLng(), t));
			return;
		}
		if (status == StatusEntrega.A_CAMINHO_CLIENTE) {
			BigDecimal t = prog.subtract(new BigDecimal("50.00"))
					.divide(new BigDecimal("50.00"), 4, RoundingMode.HALF_UP);
			entrega.setAtualLat(lerp(entrega.getLojaLat(), entrega.getDestinoLat(), t));
			entrega.setAtualLng(lerp(entrega.getLojaLng(), entrega.getDestinoLng(), t));
		}
	}

	private void avancarUmPasso(Entrega entrega) {
		if (entrega.getTipo() == TipoEntrega.RETIRADA_LOJA) {
			if (entrega.getStatus() == StatusEntrega.AGUARDANDO_RETIRADA) {
				entrega.setStatus(StatusEntrega.RETIRADA);
				entrega.setEntregueEm(LocalDateTime.now());
				entrega.setProgressoRota(new BigDecimal("100.00"));
				marcarEncomendaEntregue(entrega);
			}
			return;
		}

		ThreadLocalRandom rnd = ThreadLocalRandom.current();
		StatusEntrega status = entrega.getStatus();
		switch (status) {
		case AGUARDANDO_PARCEIRO:
			entrega.setStatus(StatusEntrega.A_CAMINHO_LOJA);
			entrega.setProgressoRota(pct(5 + rnd.nextInt(7))); // 5–11%
			interpolarAteLoja(entrega, ratio(0.15 + rnd.nextDouble() * 0.18));
			aplicarJitterGps(entrega);
			break;
		case A_CAMINHO_LOJA: {
			BigDecimal incremento = pct(6 + rnd.nextInt(8)); // +6–13%
			BigDecimal progLoja = nvl(entrega.getProgressoRota()).add(incremento);
			if (progLoja.compareTo(new BigDecimal("46.00")) >= 0 || rnd.nextInt(100) < 18) {
				entrega.setStatus(StatusEntrega.NO_LOCAL);
				entrega.setProgressoRota(new BigDecimal("50.00"));
				entrega.setAtualLat(entrega.getLojaLat());
				entrega.setAtualLng(entrega.getLojaLng());
			} else {
				entrega.setProgressoRota(progLoja.min(new BigDecimal("47.00")));
				interpolarAteLoja(entrega, ratio(0.28 + rnd.nextDouble() * 0.35));
				aplicarJitterGps(entrega);
			}
			break;
		}
		case NO_LOCAL:
			entrega.setStatus(StatusEntrega.A_CAMINHO_CLIENTE);
			entrega.setProgressoRota(pct(51 + rnd.nextInt(4))); // 51–54%
			interpolarAteCliente(entrega, ratio(0.04 + rnd.nextDouble() * 0.10));
			aplicarJitterGps(entrega);
			break;
		case A_CAMINHO_CLIENTE: {
			BigDecimal incremento = pct(5 + rnd.nextInt(9)); // +5–13%
			BigDecimal progCli = nvl(entrega.getProgressoRota()).add(incremento);
			if (progCli.compareTo(new BigDecimal("94.00")) >= 0 || rnd.nextInt(100) < 12) {
				entrega.setStatus(StatusEntrega.ENTREGUE);
				entrega.setProgressoRota(new BigDecimal("100.00"));
				entrega.setAtualLat(entrega.getDestinoLat());
				entrega.setAtualLng(entrega.getDestinoLng());
				entrega.setEntregueEm(LocalDateTime.now());
				marcarEncomendaEntregue(entrega);
			} else {
				entrega.setProgressoRota(progCli.min(new BigDecimal("93.00")));
				BigDecimal t = nvl(entrega.getProgressoRota()).subtract(new BigDecimal("50.00"))
						.divide(new BigDecimal("50.00"), 4, RoundingMode.HALF_UP);
				// leve oscilação no fator de rota (semáforos / desvios)
				t = t.add(ratio((rnd.nextDouble() - 0.5) * 0.06));
				interpolarAteCliente(entrega, t);
				aplicarJitterGps(entrega);
			}
			break;
		}
		default:
			break;
		}
	}

	/** Fecha o ciclo operacional: retirada/entrega concluída → encomenda ENTREGUE. */
	private void marcarEncomendaEntregue(Entrega entrega) {
		Encomenda encomenda = entrega != null ? entrega.getEncomenda() : null;
		if (encomenda == null || encomenda.getId() == null) {
			return;
		}
		if (encomenda.getStatus() == StatusEncomenda.ENTREGUE
				|| encomenda.getStatus() == StatusEncomenda.CANCELADA) {
			return;
		}
		encomenda.setStatus(StatusEncomenda.ENTREGUE);
		encomendaRepository.save(encomenda);
	}

	/** Qualquer avanço de rastreio exige cobrança PAGA. */
	private boolean cobrancaPagaDaEntrega(Entrega entrega) {
		Encomenda encomenda = entrega != null ? entrega.getEncomenda() : null;
		if (encomenda == null || encomenda.getId() == null) {
			return false;
		}
		Optional<Cobranca> cobranca = cobrancaService.obterPorEncomenda(encomenda.getId());
		return cobranca.isPresent() && cobranca.get().getStatus() == StatusCobranca.PAGA;
	}

	/** Pequeno ruído de GPS para a moto não "teleportar" em linha reta perfeita. */
	private void aplicarJitterGps(Entrega e) {
		if (e.getAtualLat() == null || e.getAtualLng() == null) {
			return;
		}
		ThreadLocalRandom rnd = ThreadLocalRandom.current();
		double dLat = (rnd.nextDouble() - 0.5) * 0.00045;
		double dLng = (rnd.nextDouble() - 0.5) * 0.00045;
		e.setAtualLat(e.getAtualLat().add(BigDecimal.valueOf(dLat)).setScale(7, RoundingMode.HALF_UP));
		e.setAtualLng(e.getAtualLng().add(BigDecimal.valueOf(dLng)).setScale(7, RoundingMode.HALF_UP));
	}

	private BigDecimal pct(double v) {
		return BigDecimal.valueOf(v).setScale(2, RoundingMode.HALF_UP);
	}

	private BigDecimal ratio(double v) {
		return BigDecimal.valueOf(v).setScale(4, RoundingMode.HALF_UP);
	}

	private void interpolarAteLoja(Entrega e, BigDecimal t) {
		e.setAtualLat(lerp(e.getAtualLat(), e.getLojaLat(), t));
		e.setAtualLng(lerp(e.getAtualLng(), e.getLojaLng(), t));
	}

	private void interpolarAteCliente(Entrega e, BigDecimal t) {
		e.setAtualLat(lerp(e.getLojaLat(), e.getDestinoLat(), t));
		e.setAtualLng(lerp(e.getLojaLng(), e.getDestinoLng(), t));
	}

	private BigDecimal lerp(BigDecimal a, BigDecimal b, BigDecimal t) {
		if (a == null || b == null) {
			return b != null ? b : a;
		}
		BigDecimal factor = t == null ? BigDecimal.ZERO : t;
		if (factor.compareTo(BigDecimal.ZERO) < 0) {
			factor = BigDecimal.ZERO;
		}
		if (factor.compareTo(BigDecimal.ONE) > 0) {
			factor = BigDecimal.ONE;
		}
		return a.add(b.subtract(a).multiply(factor)).setScale(7, RoundingMode.HALF_UP);
	}

	private BigDecimal nvl(BigDecimal v) {
		return v != null ? v : BigDecimal.ZERO;
	}
}
