package io.github.hvogel.clientes.rest;

import java.util.List;
import java.util.stream.Collectors;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import io.github.hvogel.clientes.model.entity.PratoDoDia;
import io.github.hvogel.clientes.model.entity.Produto;
import io.github.hvogel.clientes.rest.dto.InfoResponseDTO;
import io.github.hvogel.clientes.rest.dto.PratoDoDiaDTO;
import io.github.hvogel.clientes.service.PratoDoDiaService;
import io.github.hvogel.clientes.util.Messages;

@RestController
@RequestMapping("/api/pratos-do-dia")
public class PratoDoDiaController {

	private static final String TITULO_INFORMACAO = Messages.MSG_INFORMACAO;

	private final PratoDoDiaService service;

	public PratoDoDiaController(PratoDoDiaService service) {
		this.service = service;
	}

	@GetMapping
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public List<PratoDoDiaDTO> listar() {
		return service.obterTodos().stream().map(PratoDoDiaDTO::new).collect(Collectors.toList());
	}

	@GetMapping("/hoje")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public PratoDoDiaDTO hoje() {
		PratoDoDia prato = service.obterDeHoje()
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						Messages.PRATO_DO_DIA_NAO_ENCONTRADO));
		return new PratoDoDiaDTO(prato);
	}

	@GetMapping("{id}")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public PratoDoDiaDTO obter(@PathVariable Integer id) {
		PratoDoDia prato = service.obterPorId(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						Messages.PRATO_DO_DIA_NAO_ENCONTRADO));
		return new PratoDoDiaDTO(prato);
	}

	@PostMapping
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	@ResponseStatus(HttpStatus.CREATED)
	public PratoDoDiaDTO salvar(@RequestBody @Valid PratoDoDiaDTO dto) {
		PratoDoDia entity = mapDtoToEntity(dto);
		PratoDoDia salvo = service.salvar(entity);
		PratoDoDiaDTO resposta = new PratoDoDiaDTO(salvo);
		resposta.setInfoResponseDTO(InfoResponseDTO.builder()
				.withMensagem("Prato do dia criado com sucesso.")
				.withTitulo(TITULO_INFORMACAO)
				.build());
		return resposta;
	}

	@PutMapping("{id}")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	@ResponseStatus(HttpStatus.OK)
	public PratoDoDiaDTO atualizar(@PathVariable Integer id, @RequestBody @Valid PratoDoDiaDTO dto) {
		PratoDoDia existente = service.obterPorId(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						Messages.PRATO_DO_DIA_NAO_ENCONTRADO));
		Integer produtoAnteriorId = existente.getProduto() != null ? existente.getProduto().getId() : null;
		boolean trocouProduto = dto.getProdutoId() != null && !dto.getProdutoId().equals(produtoAnteriorId);

		existente.setDiaSemana(dto.getDiaSemana());
		existente.setTitulo(dto.getTitulo());
		existente.setDescricao(dto.getDescricao());
		existente.setDescontoPercentual(dto.getDescontoPercentual());
		existente.setAtivo(dto.getAtivo() == null ? Boolean.TRUE : dto.getAtivo());
		Produto produto = new Produto();
		produto.setId(dto.getProdutoId());
		existente.setProduto(produto);

		PratoDoDia salvo = service.atualizar(existente, trocouProduto);
		PratoDoDiaDTO resposta = new PratoDoDiaDTO(salvo);
		resposta.setInfoResponseDTO(InfoResponseDTO.builder()
				.withMensagem(trocouProduto
						? "Prato do dia atualizado — título e descrição alinhados ao novo produto."
						: "Prato do dia atualizado com sucesso.")
				.withTitulo(TITULO_INFORMACAO)
				.build());
		return resposta;
	}

	@DeleteMapping("{id}")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	@ResponseStatus(HttpStatus.OK)
	public InfoResponseDTO deletar(@PathVariable Integer id) {
		PratoDoDia prato = service.obterPorId(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						Messages.PRATO_DO_DIA_NAO_ENCONTRADO));
		service.deletar(prato);
		return InfoResponseDTO.builder()
				.withMensagem("Prato do dia excluído com sucesso.")
				.withTitulo(TITULO_INFORMACAO)
				.build();
	}

	private PratoDoDia mapDtoToEntity(PratoDoDiaDTO dto) {
		PratoDoDia entity = new PratoDoDia();
		entity.setDiaSemana(dto.getDiaSemana());
		entity.setTitulo(dto.getTitulo());
		entity.setDescricao(dto.getDescricao());
		entity.setDescontoPercentual(dto.getDescontoPercentual());
		entity.setAtivo(dto.getAtivo() == null ? Boolean.TRUE : dto.getAtivo());
		Produto produto = new Produto();
		produto.setId(dto.getProdutoId());
		entity.setProduto(produto);
		return entity;
	}
}
