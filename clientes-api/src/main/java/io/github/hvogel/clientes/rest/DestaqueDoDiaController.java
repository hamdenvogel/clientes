package io.github.hvogel.clientes.rest;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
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
import org.springframework.web.server.ResponseStatusException;

import io.github.hvogel.clientes.model.entity.DestaqueDoDia;
import io.github.hvogel.clientes.model.entity.Produto;
import io.github.hvogel.clientes.rest.dto.DestaqueDoDiaDTO;
import io.github.hvogel.clientes.rest.dto.InfoResponseDTO;
import io.github.hvogel.clientes.service.DestaqueDoDiaService;
import io.github.hvogel.clientes.util.Messages;

@RestController
@RequestMapping("/api/destaques-do-dia")
public class DestaqueDoDiaController {

	private static final String TITULO_INFORMACAO = Messages.MSG_INFORMACAO;

	private final DestaqueDoDiaService service;

	public DestaqueDoDiaController(DestaqueDoDiaService service) {
		this.service = service;
	}

	@GetMapping
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public List<DestaqueDoDiaDTO> listar(
			@RequestParam(value = "data", required = false)
			@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
		List<DestaqueDoDia> lista = data != null ? service.obterPorData(data) : service.obterTodos();
		return lista.stream().map(DestaqueDoDiaDTO::new).collect(Collectors.toList());
	}

	@GetMapping("/hoje")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public List<DestaqueDoDiaDTO> hoje() {
		return service.obterAtivosDeHoje().stream().map(DestaqueDoDiaDTO::new).collect(Collectors.toList());
	}

	@GetMapping("{id}")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public DestaqueDoDiaDTO obter(@PathVariable Integer id) {
		DestaqueDoDia destaque = service.obterPorId(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						Messages.DESTAQUE_DO_DIA_NAO_ENCONTRADO));
		return new DestaqueDoDiaDTO(destaque);
	}

	@PostMapping
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	@ResponseStatus(HttpStatus.CREATED)
	public DestaqueDoDiaDTO salvar(@RequestBody @Valid DestaqueDoDiaDTO dto) {
		DestaqueDoDia salvo = service.salvar(mapDtoToEntity(dto));
		DestaqueDoDiaDTO resposta = new DestaqueDoDiaDTO(salvo);
		resposta.setInfoResponseDTO(InfoResponseDTO.builder()
				.withMensagem("Destaque do dia criado com sucesso.")
				.withTitulo(TITULO_INFORMACAO)
				.build());
		return resposta;
	}

	@PutMapping("{id}")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	@ResponseStatus(HttpStatus.OK)
	public DestaqueDoDiaDTO atualizar(@PathVariable Integer id, @RequestBody @Valid DestaqueDoDiaDTO dto) {
		DestaqueDoDia existente = service.obterPorId(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						Messages.DESTAQUE_DO_DIA_NAO_ENCONTRADO));

		existente.setDataDestaque(dto.getDataDestaque());
		existente.setOrdem(dto.getOrdem());
		existente.setTitulo(dto.getTitulo());
		existente.setDescricao(dto.getDescricao());
		existente.setAtivo(dto.getAtivo() == null ? Boolean.TRUE : dto.getAtivo());
		Produto produto = new Produto();
		produto.setId(dto.getProdutoId());
		existente.setProduto(produto);

		DestaqueDoDia salvo = service.atualizar(existente);
		DestaqueDoDiaDTO resposta = new DestaqueDoDiaDTO(salvo);
		resposta.setInfoResponseDTO(InfoResponseDTO.builder()
				.withMensagem("Destaque do dia atualizado com sucesso.")
				.withTitulo(TITULO_INFORMACAO)
				.build());
		return resposta;
	}

	@DeleteMapping("{id}")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	@ResponseStatus(HttpStatus.OK)
	public InfoResponseDTO deletar(@PathVariable Integer id) {
		DestaqueDoDia destaque = service.obterPorId(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						Messages.DESTAQUE_DO_DIA_NAO_ENCONTRADO));
		service.deletar(destaque);
		return InfoResponseDTO.builder()
				.withMensagem("Destaque do dia excluído com sucesso.")
				.withTitulo(TITULO_INFORMACAO)
				.build();
	}

	private DestaqueDoDia mapDtoToEntity(DestaqueDoDiaDTO dto) {
		DestaqueDoDia entity = new DestaqueDoDia();
		entity.setDataDestaque(dto.getDataDestaque());
		entity.setOrdem(dto.getOrdem() != null ? dto.getOrdem() : 1);
		entity.setTitulo(dto.getTitulo());
		entity.setDescricao(dto.getDescricao());
		entity.setAtivo(dto.getAtivo() == null ? Boolean.TRUE : dto.getAtivo());
		Produto produto = new Produto();
		produto.setId(dto.getProdutoId());
		entity.setProduto(produto);
		return entity;
	}
}
