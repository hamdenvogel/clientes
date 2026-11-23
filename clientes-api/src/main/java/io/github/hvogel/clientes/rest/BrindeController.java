package io.github.hvogel.clientes.rest;

import java.util.List;
import java.util.stream.Collectors;

import jakarta.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import io.github.hvogel.clientes.model.entity.Brinde;
import io.github.hvogel.clientes.rest.dto.BrindeDTO;
import io.github.hvogel.clientes.rest.dto.InfoResponseDTO;
import io.github.hvogel.clientes.service.BrindeService;
import io.github.hvogel.clientes.util.Messages;

@RestController
@RequestMapping("/api/brindes")
public class BrindeController {

	private static final String TITULO_INFORMACAO = Messages.MSG_INFORMACAO;

	private final BrindeService service;

	public BrindeController(BrindeService service) {
		this.service = service;
	}

	@GetMapping
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public List<BrindeDTO> listar(
			@RequestParam(value = "ativos", required = false, defaultValue = "false") boolean apenasAtivos) {
		List<Brinde> lista = apenasAtivos ? service.obterAtivos() : service.obterTodos();
		return lista.stream().map(BrindeDTO::new).collect(Collectors.toList());
	}

	@GetMapping("{id}")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public BrindeDTO obter(@PathVariable Integer id) {
		Brinde brinde = service.obterPorId(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, Messages.BRINDE_NAO_ENCONTRADO));
		return new BrindeDTO(brinde);
	}

	@PostMapping
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	@ResponseStatus(HttpStatus.CREATED)
	public BrindeDTO salvar(@RequestBody @Valid BrindeDTO dto) {
		Brinde entity = mapDto(dto);
		Brinde salvo = service.salvar(entity);
		BrindeDTO resposta = new BrindeDTO(salvo);
		resposta.setInfoResponseDTO(InfoResponseDTO.builder()
				.withMensagem("Brinde criado com sucesso.")
				.withTitulo(TITULO_INFORMACAO)
				.build());
		return resposta;
	}

	@PutMapping("{id}")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	@ResponseStatus(HttpStatus.OK)
	public BrindeDTO atualizar(@PathVariable Integer id, @RequestBody @Valid BrindeDTO dto) {
		Brinde entity = mapDto(dto);
		entity.setId(id);
		Brinde salvo = service.atualizar(entity);
		BrindeDTO resposta = new BrindeDTO(salvo);
		resposta.setInfoResponseDTO(InfoResponseDTO.builder()
				.withMensagem("Brinde atualizado com sucesso.")
				.withTitulo(TITULO_INFORMACAO)
				.build());
		return resposta;
	}

	@DeleteMapping("{id}")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	@ResponseStatus(HttpStatus.OK)
	public InfoResponseDTO deletar(@PathVariable Integer id) {
		Brinde brinde = service.obterPorId(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, Messages.BRINDE_NAO_ENCONTRADO));
		service.deletar(brinde);
		return InfoResponseDTO.builder()
				.withMensagem("Brinde excluído com sucesso.")
				.withTitulo(TITULO_INFORMACAO)
				.build();
	}

	@PostMapping("{id}/foto")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	@ResponseStatus(HttpStatus.CREATED)
	public BrindeDTO uploadFoto(@PathVariable Integer id, @RequestParam("file") MultipartFile file) {
		Brinde salvo = service.salvarFoto(id, file);
		BrindeDTO resposta = new BrindeDTO(salvo);
		resposta.setInfoResponseDTO(InfoResponseDTO.builder()
				.withMensagem("Foto do brinde salva.")
				.withTitulo(TITULO_INFORMACAO)
				.build());
		return resposta;
	}

	@GetMapping("{id}/foto")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public ResponseEntity<byte[]> obterFoto(@PathVariable Integer id) {
		Brinde brinde = service.obterPorId(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, Messages.BRINDE_NAO_ENCONTRADO));
		if (!brinde.temFoto()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Brinde sem foto.");
		}
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.valueOf(brinde.getMimeType()));
		headers.setContentLength(brinde.getData().length);
		return new ResponseEntity<>(brinde.getData(), headers, HttpStatus.OK);
	}

	@DeleteMapping("{id}/foto")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	@ResponseStatus(HttpStatus.OK)
	public InfoResponseDTO removerFoto(@PathVariable Integer id) {
		service.removerFoto(id);
		return InfoResponseDTO.builder()
				.withMensagem("Foto do brinde removida.")
				.withTitulo(TITULO_INFORMACAO)
				.build();
	}

	private Brinde mapDto(BrindeDTO dto) {
		Brinde entity = new Brinde();
		entity.setId(dto.getId());
		entity.setNome(dto.getNome());
		entity.setDescricao(dto.getDescricao());
		entity.setEstoque(dto.getEstoque() == null ? 0 : dto.getEstoque());
		entity.setAtivo(dto.getAtivo() == null ? Boolean.TRUE : dto.getAtivo());
		return entity;
	}
}
