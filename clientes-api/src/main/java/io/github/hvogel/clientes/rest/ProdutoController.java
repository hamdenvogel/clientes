package io.github.hvogel.clientes.rest;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.domain.Sort.Order;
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

import io.github.hvogel.clientes.criteria.SearchCriteria;
import io.github.hvogel.clientes.enums.StatusProduto;
import io.github.hvogel.clientes.exception.RegraNegocioException;
import io.github.hvogel.clientes.model.entity.Produto;
import io.github.hvogel.clientes.model.entity.ProdutoImagem;
import io.github.hvogel.clientes.rest.dto.InfoResponseDTO;
import io.github.hvogel.clientes.rest.dto.PadariaEnriquecerResultadoDTO;
import io.github.hvogel.clientes.rest.dto.ProdutoDTO;
import io.github.hvogel.clientes.rest.dto.ProdutoImagemDTO;
import io.github.hvogel.clientes.rest.dto.TotalProdutosDTO;
import io.github.hvogel.clientes.service.NatalinosCardapioService;
import io.github.hvogel.clientes.service.PadariaCardapioService;
import io.github.hvogel.clientes.service.ProdutoImagemService;
import io.github.hvogel.clientes.service.ProdutoService;
import io.github.hvogel.clientes.service.TotalProdutosService;

import io.github.hvogel.clientes.util.Messages;

@RestController
@RequestMapping("/api/produtos")
public class ProdutoController {

	private static final String TITULO_INFORMACAO = Messages.MSG_INFORMACAO;
	private static final String PRODUTO_NAO_ENCONTRADO = Messages.PRODUTO_NAO_ENCONTRADO;

	private final ProdutoService produtoService;
	private final TotalProdutosService totalProdutosService;
	private final ProdutoImagemService produtoImagemService;
	private final PadariaCardapioService padariaCardapioService;
	private final NatalinosCardapioService natalinosCardapioService;

	public ProdutoController(ProdutoService produtoService, TotalProdutosService totalProdutosService,
			ProdutoImagemService produtoImagemService, PadariaCardapioService padariaCardapioService,
			NatalinosCardapioService natalinosCardapioService) {
		super();
		this.produtoService = produtoService;
		this.totalProdutosService = totalProdutosService;
		this.produtoImagemService = produtoImagemService;
		this.padariaCardapioService = padariaCardapioService;
		this.natalinosCardapioService = natalinosCardapioService;
	}

	@PostMapping
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	@ResponseStatus(HttpStatus.CREATED)
	public ProdutoDTO salvar(@RequestBody @Valid ProdutoDTO dto) {
		Produto produto = mapDtoToEntity(dto);

		InfoResponseDTO infoResponseDTO = InfoResponseDTO.builder()
				.withMensagem("Produto criado com sucesso.")
				.withTitulo(TITULO_INFORMACAO)
				.build();

		try {
			produtoService.salvar(produto);
		} catch (RegraNegocioException e) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
		}
		dto.setInfoResponseDTO(infoResponseDTO);
		dto.setId(produto.getId());

		return dto;
	}

	@PutMapping("{id}")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	@ResponseStatus(HttpStatus.OK)
	public InfoResponseDTO atualizar(@PathVariable Integer id, @RequestBody @Valid ProdutoDTO dto) {
		try {
			Produto produto = produtoService.obterPorId(id)
					.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, PRODUTO_NAO_ENCONTRADO));
			produto.setDescricao(dto.getDescricao());
			produto.setCategoria(dto.getCategoria());
			produto.setTamanho(dto.getTamanho());
			produto.setSabor(dto.getSabor());
			produto.setCodigoReferencia(dto.getCodigoReferencia());
			produto.setDetalhes(dto.getDetalhes());
			produto.setServePessoas(dto.getServePessoas());
			produto.setPreco(dto.getPreco());
			produto.setEstoque(dto.getEstoque());
			produto.setLancamento(Boolean.TRUE.equals(dto.getLancamento()));
			produto.setFavorito(Boolean.TRUE.equals(dto.getFavorito()));
			produto.setGourmet(Boolean.TRUE.equals(dto.getGourmet()));
			produto.setSobremesaEspecial(Boolean.TRUE.equals(dto.getSobremesaEspecial()));
			produto.setStatus(dto.getStatus() != null ? dto.getStatus() : StatusProduto.DISPONIVEL);
			produto.setDataEstreia(dto.getDataEstreia());
			validarStatusProduto(produto);
			produto.setId(id);
			produtoService.atualizar(produto);

		} catch (RegraNegocioException e) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
		}

		return InfoResponseDTO.builder()
				.withMensagem("Produto atualizado com sucesso.")
				.withTitulo(TITULO_INFORMACAO)
				.build();
	}

	@DeleteMapping("{id}")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	@ResponseStatus(HttpStatus.OK)
	public InfoResponseDTO deletar(@PathVariable Integer id) {

		Produto produto = produtoService.obterPorId(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, PRODUTO_NAO_ENCONTRADO));
		produtoService.deletar(produto);

		return InfoResponseDTO.builder()
				.withMensagem("Produto deletado com sucesso.")
				.withTitulo(TITULO_INFORMACAO)
				.build();
	}

	@GetMapping
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public List<Produto> obterTodos() {
		return produtoService.obterTodos();
	}

	@GetMapping("{id}")
	public Produto obterPorId(@PathVariable Integer id) {
		return produtoService.obterPorId(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, PRODUTO_NAO_ENCONTRADO));
	}

	@GetMapping("totalProdutos")
	public TotalProdutosDTO obterTotalProdutos() {
		return TotalProdutosDTO.builder()
				.withTotalProdutos(totalProdutosService.obterTotalProdutos())
				.build();
	}

	/**
	 * Insere até N produtos faltantes do catálogo da padaria (lançamentos primeiro).
	 */
	@PostMapping("enriquecer-cardapio")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public PadariaEnriquecerResultadoDTO enriquecerCardapio(
			@RequestParam(value = "quantidade", defaultValue = "10") Integer quantidade,
			@RequestParam(value = "atualizarImagens", defaultValue = "false") boolean atualizarImagens) {
		try {
			return padariaCardapioService.enriquecer(quantidade == null ? 10 : quantidade, atualizarImagens);
		} catch (RegraNegocioException e) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
		}
	}

	/**
	 * Insere itens faltantes do catálogo natalino (carnes, doces, kits, etc.).
	 */
	@PostMapping("enriquecer-natalinos")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public PadariaEnriquecerResultadoDTO enriquecerNatalinos(
			@RequestParam(value = "quantidade", defaultValue = "50") Integer quantidade,
			@RequestParam(value = "atualizarImagens", defaultValue = "true") boolean atualizarImagens) {
		try {
			return natalinosCardapioService.enriquecer(quantidade == null ? 50 : quantidade, atualizarImagens);
		} catch (RegraNegocioException e) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
		}
	}

	@PostMapping("pesquisa-avancada-criteria")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public Page<Produto> specification(
			@RequestParam(value = "page", defaultValue = "0") Integer pagina,
			@RequestParam(value = "size", defaultValue = "4") Integer tamanhoPagina,
			@RequestParam(value = "sort", defaultValue = "descricao,asc") String[] sort,
			@RequestBody List<SearchCriteria> searchCriteria) {

		List<Order> orders = buildSortOrders(sort);

		Pageable pageable = PageRequest.of(pagina, tamanhoPagina, Sort.by(orders));
		return produtoService.executaCriteria(searchCriteria, pageable);
	}

	@GetMapping("pesquisa-avancada")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public Page<Produto> list(
			@RequestParam(value = "page", defaultValue = "0") Integer pagina,
			@RequestParam(value = "size", defaultValue = "10") Integer tamanhoPagina,
			@RequestParam(value = "sort", defaultValue = "descricao,asc") String[] sort,
			@RequestParam(value = "descricao", required = false) String descricao,
			@RequestParam(value = "categoria", required = false) String categoria,
			@RequestParam(value = "sabor", required = false) String sabor,
			@RequestParam(value = "tamanho", required = false) String tamanho,
			@RequestParam(value = "lancamento", required = false) Boolean lancamento) {

		List<Order> orders = buildSortOrders(sort);

		Pageable pageable = PageRequest.of(pagina, tamanhoPagina, Sort.by(orders));
		boolean temDescricao = descricao != null && !descricao.isBlank();
		boolean temCategoria = categoria != null && !categoria.isBlank();
		boolean temSabor = sabor != null && !sabor.isBlank();
		boolean temTamanho = tamanho != null && !tamanho.isBlank();
		boolean temLancamento = lancamento != null;

		if (temDescricao || temCategoria || temSabor || temTamanho || temLancamento) {
			return produtoService.pesquisar(descricao, categoria, sabor, tamanho, lancamento, pageable);
		}
		return produtoService.recuperarTodos(pageable);
	}

	@PostMapping("{id}/imagens")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	@ResponseStatus(HttpStatus.CREATED)
	public ProdutoImagemDTO uploadImagem(@PathVariable Integer id,
			@RequestParam("file") MultipartFile file,
			@RequestParam(value = "principal", defaultValue = "false") boolean principal) {
		try {
			ProdutoImagem imagem = produtoImagemService.salvar(id, file, principal);
			return new ProdutoImagemDTO(imagem);
		} catch (IllegalArgumentException e) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
		} catch (java.io.IOException e) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erro ao salvar imagem.", e);
		}
	}

	@GetMapping("{id}/imagens")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public List<ProdutoImagemDTO> listarImagens(@PathVariable Integer id) {
		return produtoImagemService.listarPorProduto(id).stream()
				.map(ProdutoImagemDTO::new)
				.collect(Collectors.toList());
	}

	@GetMapping("{id}/imagens/principal")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public ResponseEntity<byte[]> obterImagemPrincipal(@PathVariable Integer id) {
		// 204 quando não há foto — evita 404 ruidoso no console do balcão/cardápio
		return produtoImagemService.obterPrincipal(id)
				.map(this::toImageResponse)
				.orElseGet(() -> ResponseEntity.noContent().build());
	}

	@GetMapping("{id}/imagens/{imagemId}")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public ResponseEntity<byte[]> obterImagem(@PathVariable Integer id, @PathVariable Integer imagemId) {
		ProdutoImagem imagem = produtoImagemService.obterPorId(id, imagemId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Imagem nao encontrada."));
		return toImageResponse(imagem);
	}

	@PutMapping("{id}/imagens/{imagemId}/principal")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	@ResponseStatus(HttpStatus.OK)
	public InfoResponseDTO definirPrincipal(@PathVariable Integer id, @PathVariable Integer imagemId) {
		produtoImagemService.definirPrincipal(id, imagemId);
		return InfoResponseDTO.builder()
				.withMensagem("Imagem principal atualizada com sucesso.")
				.withTitulo(TITULO_INFORMACAO)
				.build();
	}

	@DeleteMapping("{id}/imagens/{imagemId}")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	@ResponseStatus(HttpStatus.OK)
	public InfoResponseDTO deletarImagem(@PathVariable Integer id, @PathVariable Integer imagemId) {
		produtoImagemService.deletar(id, imagemId);
		return InfoResponseDTO.builder()
				.withMensagem("Imagem removida com sucesso.")
				.withTitulo(TITULO_INFORMACAO)
				.build();
	}

	private ResponseEntity<byte[]> toImageResponse(ProdutoImagem imagem) {
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.valueOf(imagem.getMimeType()));
		headers.setContentLength(imagem.getData() == null ? 0 : imagem.getData().length);
		return new ResponseEntity<>(imagem.getData(), headers, HttpStatus.OK);
	}

	private Produto mapDtoToEntity(ProdutoDTO dto) {
		Produto produto = new Produto();
		produto.setDescricao(dto.getDescricao());
		produto.setCategoria(dto.getCategoria());
		produto.setTamanho(dto.getTamanho());
		produto.setSabor(dto.getSabor());
		produto.setCodigoReferencia(dto.getCodigoReferencia());
		produto.setDetalhes(dto.getDetalhes());
		produto.setServePessoas(dto.getServePessoas());
		produto.setPreco(dto.getPreco());
		produto.setEstoque(dto.getEstoque() != null ? dto.getEstoque() : 0);
		produto.setLancamento(Boolean.TRUE.equals(dto.getLancamento()));
		produto.setFavorito(Boolean.TRUE.equals(dto.getFavorito()));
		produto.setGourmet(Boolean.TRUE.equals(dto.getGourmet()));
		produto.setSobremesaEspecial(Boolean.TRUE.equals(dto.getSobremesaEspecial()));
		produto.setStatus(dto.getStatus() != null ? dto.getStatus() : StatusProduto.DISPONIVEL);
		produto.setDataEstreia(dto.getDataEstreia());
		validarStatusProduto(produto);
		return produto;
	}

	private void validarStatusProduto(Produto produto) {
		if (produto.getStatus() == StatusProduto.ESTREIA && produto.getDataEstreia() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Informe a data e hora da estreia do produto.");
		}
		if (produto.getStatus() != StatusProduto.ESTREIA) {
			produto.setDataEstreia(null);
		}
	}

	private List<Order> buildSortOrders(String[] sort) {
		List<Order> orders = new ArrayList<>();

		if (sort[0].contains(",")) {
			for (String sortOrder : sort) {
				String[] sortParts = sortOrder.split(",");
				Direction direction = "asc".equals(sortParts[1]) ? Direction.ASC : Direction.DESC;
				orders.add(new Order(direction, sortParts[0]));
			}
		} else {
			Direction direction = Direction.ASC;
			if (sort.length > 1) {
				direction = "asc".equals(sort[1]) ? Direction.ASC : Direction.DESC;
			}
			orders.add(new Order(direction, sort[0]));
		}

		return orders;
	}

}
