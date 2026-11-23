package io.github.hvogel.clientes.rest;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import io.github.hvogel.clientes.config.IfoodShippingProperties;
import io.github.hvogel.clientes.enums.StatusEntrega;
import io.github.hvogel.clientes.enums.TipoEntrega;
import io.github.hvogel.clientes.model.entity.Entrega;
import io.github.hvogel.clientes.rest.dto.EntregaDTO;
import io.github.hvogel.clientes.rest.dto.FecharEncomendaEntregaDTO;
import io.github.hvogel.clientes.rest.dto.InfoResponseDTO;
import io.github.hvogel.clientes.service.EntregaService;
import io.github.hvogel.clientes.service.payment.FreteDevCalculator;
import io.github.hvogel.clientes.util.Messages;

@RestController
@RequestMapping("/api/entregas")
public class EntregaController {

	private static final String TITULO_INFORMACAO = Messages.MSG_INFORMACAO;

	private final EntregaService service;
	private final IfoodShippingProperties shippingProperties;

	public EntregaController(EntregaService service, IfoodShippingProperties shippingProperties) {
		this.service = service;
		this.shippingProperties = shippingProperties;
	}

	@GetMapping
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public List<EntregaDTO> listar() {
		return service.obterTodos().stream().map(this::toDto).collect(Collectors.toList());
	}

	@GetMapping("{id}")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public EntregaDTO obter(@PathVariable Integer id) {
		Entrega entrega = service.obterPorId(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, Messages.ENTREGA_NAO_ENCONTRADA));
		return toDto(entrega);
	}

	@GetMapping("/por-encomenda/{encomendaId}")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public EntregaDTO porEncomenda(@PathVariable Integer encomendaId) {
		Entrega entrega = service.obterPorEncomenda(encomendaId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, Messages.ENTREGA_NAO_ENCONTRADA));
		if (entrega.getId() != null) {
			entrega = service.sincronizarRastreio(entrega.getId());
		}
		return toDto(entrega);
	}

	@PostMapping("/fechar-encomenda")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	@ResponseStatus(HttpStatus.CREATED)
	public EntregaDTO fecharEncomenda(@RequestBody @Valid FecharEncomendaEntregaDTO dto) {
		Entrega entrega = service.fecharEncomendaComEntrega(dto.getEncomendaId(), dto.getTipoEntrega());
		EntregaDTO resposta = toDto(entrega);
		String msg = entrega.getTipo() == TipoEntrega.ENTREGA_ENDERECO
				? "Encomenda fechada com entrega no endereço. Frete calculado e cobrança gerada. Rastreio iFood iniciado."
				: "Encomenda fechada com retirada na loja. Cobrança gerada sem frete.";
		resposta.setInfoResponseDTO(InfoResponseDTO.builder()
				.withMensagem(msg)
				.withTitulo(TITULO_INFORMACAO)
				.build());
		return resposta;
	}

	@PostMapping("{id}/avancar-rastreio")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	@ResponseStatus(HttpStatus.OK)
	public EntregaDTO avancarRastreio(@PathVariable Integer id) {
		Entrega entrega = service.avancarRastreio(id);
		EntregaDTO resposta = toDto(entrega);
		resposta.setInfoResponseDTO(InfoResponseDTO.builder()
				.withMensagem("Rastreio atualizado.")
				.withTitulo(TITULO_INFORMACAO)
				.build());
		return resposta;
	}

	private EntregaDTO toDto(Entrega entrega) {
		EntregaDTO dto = new EntregaDTO(entrega);
		dto.setLojaNome(shippingProperties.getLojaNome());
		if (entrega.getTipo() == TipoEntrega.ENTREGA_ENDERECO
				&& entrega.getStatus() != StatusEntrega.ENTREGUE
				&& entrega.getStatus() != StatusEntrega.CANCELADA) {
			Integer seedEta = entrega.getId() != null
					? Objects.hash(entrega.getId(),
							entrega.getStatus() != null ? entrega.getStatus().name() : "",
							entrega.getProgressoRota() != null
									? entrega.getProgressoRota().intValue() : 0)
					: null;
			dto.setEtaMinutos(FreteDevCalculator.estimarEtaMinutos(entrega.getProgressoRota(), seedEta));
		} else if (entrega.getStatus() == StatusEntrega.ENTREGUE) {
			dto.setEtaMinutos(0);
		}
		return dto;
	}
}
