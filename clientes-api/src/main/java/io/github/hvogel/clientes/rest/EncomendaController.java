package io.github.hvogel.clientes.rest;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import io.github.hvogel.clientes.enums.StatusEncomenda;
import io.github.hvogel.clientes.model.entity.Encomenda;
import io.github.hvogel.clientes.rest.dto.EncomendaCancelamentoDTO;
import io.github.hvogel.clientes.rest.dto.EncomendaDTO;
import io.github.hvogel.clientes.rest.dto.InfoResponseDTO;
import io.github.hvogel.clientes.service.EncomendaService;
import io.github.hvogel.clientes.service.impl.UserDetailsImpl;
import io.github.hvogel.clientes.util.Messages;

@RestController
@RequestMapping("/api/encomendas")
public class EncomendaController {

	private static final String TITULO_INFORMACAO = Messages.MSG_INFORMACAO;

	private final EncomendaService service;

	public EncomendaController(EncomendaService service) {
		this.service = service;
	}

	@GetMapping
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public List<EncomendaDTO> listar(@RequestParam(value = "clienteId", required = false) Integer clienteId) {
		List<Encomenda> lista = clienteId != null
				? service.obterPorCliente(clienteId)
				: service.obterTodos();
		return lista.stream().map(EncomendaDTO::new).collect(Collectors.toList());
	}

	@GetMapping("/minhas")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public List<EncomendaDTO> minhas(Authentication authentication) {
		Long usuarioId = extrairUsuarioId(authentication);
		return service.obterMinhas(usuarioId).stream().map(EncomendaDTO::new).collect(Collectors.toList());
	}

	@GetMapping("{id}")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public EncomendaDTO obter(@PathVariable Integer id) {
		Encomenda encomenda = service.obterPorId(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, Messages.ENCOMENDA_NAO_ENCONTRADA));
		return new EncomendaDTO(encomenda);
	}

	@PostMapping
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	@ResponseStatus(HttpStatus.CREATED)
	public EncomendaDTO salvar(@RequestBody @Valid EncomendaDTO dto) {
		Encomenda salvo = service.salvar(dto);
		EncomendaDTO resposta = new EncomendaDTO(salvo);
		resposta.setInfoResponseDTO(InfoResponseDTO.builder()
				.withMensagem("Encomenda criada com sucesso.")
				.withTitulo(TITULO_INFORMACAO)
				.build());
		return resposta;
	}

	@PutMapping("{id}")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	@ResponseStatus(HttpStatus.OK)
	public EncomendaDTO atualizar(@PathVariable Integer id, @RequestBody @Valid EncomendaDTO dto) {
		Encomenda salvo = service.atualizar(id, dto);
		EncomendaDTO resposta = new EncomendaDTO(salvo);
		resposta.setInfoResponseDTO(InfoResponseDTO.builder()
				.withMensagem("Encomenda atualizada com sucesso.")
				.withTitulo(TITULO_INFORMACAO)
				.build());
		return resposta;
	}

	@PostMapping("{id}/cancelar")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	@ResponseStatus(HttpStatus.OK)
	public EncomendaCancelamentoDTO cancelar(@PathVariable Integer id,
			@RequestBody(required = false) Map<String, String> body) {
		String motivo = body != null ? body.get("motivo") : null;
		return service.cancelar(id, motivo);
	}

	@PutMapping("{id}/status")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	@ResponseStatus(HttpStatus.OK)
	public EncomendaDTO atualizarStatus(@PathVariable Integer id, @RequestBody Map<String, String> body) {
		String raw = body != null ? body.get("status") : null;
		StatusEncomenda status;
		try {
			status = StatusEncomenda.valueOf(raw);
		} catch (Exception e) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status inválido.");
		}
		Encomenda salvo = service.atualizarStatus(id, status);
		EncomendaDTO resposta = new EncomendaDTO(salvo);
		String mensagem = status == StatusEncomenda.FECHADA
				? "Encomenda fechada."
				: "Status da encomenda atualizado.";
		resposta.setInfoResponseDTO(InfoResponseDTO.builder()
				.withMensagem(mensagem)
				.withTitulo(TITULO_INFORMACAO)
				.build());
		return resposta;
	}

	@DeleteMapping("{id}")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	@ResponseStatus(HttpStatus.OK)
	public InfoResponseDTO deletar(@PathVariable Integer id) {
		Encomenda encomenda = service.obterPorId(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, Messages.ENCOMENDA_NAO_ENCONTRADA));
		service.deletar(encomenda);
		return InfoResponseDTO.builder()
				.withMensagem("Encomenda excluída com sucesso.")
				.withTitulo(TITULO_INFORMACAO)
				.build();
	}

	private Long extrairUsuarioId(Authentication authentication) {
		if (authentication == null || !(authentication.getPrincipal() instanceof UserDetailsImpl)) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não autenticado.");
		}
		return ((UserDetailsImpl) authentication.getPrincipal()).getId();
	}
}
