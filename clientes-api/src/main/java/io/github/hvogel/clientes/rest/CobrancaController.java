package io.github.hvogel.clientes.rest;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import io.github.hvogel.clientes.enums.MeioPagamento;
import io.github.hvogel.clientes.model.entity.Cobranca;
import io.github.hvogel.clientes.rest.dto.CobrancaDTO;
import io.github.hvogel.clientes.rest.dto.InfoResponseDTO;
import io.github.hvogel.clientes.service.CobrancaService;
import io.github.hvogel.clientes.util.Messages;

@RestController
@RequestMapping("/api/cobrancas")
public class CobrancaController {

	private static final String TITULO_INFORMACAO = Messages.MSG_INFORMACAO;

	private final CobrancaService service;

	public CobrancaController(CobrancaService service) {
		this.service = service;
	}

	@GetMapping
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public List<CobrancaDTO> listar() {
		return service.obterTodos().stream().map(CobrancaDTO::new).collect(Collectors.toList());
	}

	@GetMapping("{id}")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public CobrancaDTO obter(@PathVariable Integer id) {
		Cobranca cobranca = service.obterPorId(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, Messages.COBRANCA_NAO_ENCONTRADA));
		return new CobrancaDTO(cobranca);
	}

	@GetMapping("/por-encomenda/{encomendaId}")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public CobrancaDTO porEncomenda(@PathVariable Integer encomendaId) {
		Cobranca cobranca = service.obterPorEncomenda(encomendaId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, Messages.COBRANCA_NAO_ENCONTRADA));
		return new CobrancaDTO(cobranca);
	}

	@PostMapping("{id}/confirmar-pagamento")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	@ResponseStatus(HttpStatus.OK)
	public CobrancaDTO confirmarPagamento(@PathVariable Integer id, @RequestBody Map<String, String> body) {
		String raw = body != null ? body.get("meio") : null;
		MeioPagamento meio;
		try {
			meio = MeioPagamento.valueOf(raw);
		} catch (Exception e) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Meio inválido. Use BOLETO ou PIX.");
		}
		Cobranca pago = service.confirmarPagamento(id, meio);
		CobrancaDTO dto = new CobrancaDTO(pago);
		dto.setInfoResponseDTO(InfoResponseDTO.builder()
				.withMensagem("Pagamento confirmado via " + meio.name() + ".")
				.withTitulo(TITULO_INFORMACAO)
				.build());
		return dto;
	}

	@GetMapping(value = "{id}/pix-qrcode", produces = MediaType.IMAGE_PNG_VALUE)
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public ResponseEntity<byte[]> pixQrCode(@PathVariable Integer id) {
		byte[] png = service.gerarPixQrPng(id);
		return ResponseEntity.ok()
				.header(HttpHeaders.CACHE_CONTROL, "no-store")
				.contentType(MediaType.IMAGE_PNG)
				.body(png);
	}

	@GetMapping(value = "{id}/boleto-barcode", produces = MediaType.IMAGE_PNG_VALUE)
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public ResponseEntity<byte[]> boletoBarcode(@PathVariable Integer id) {
		byte[] png = service.gerarBoletoBarcodePng(id);
		return ResponseEntity.ok()
				.header(HttpHeaders.CACHE_CONTROL, "no-store")
				.contentType(MediaType.IMAGE_PNG)
				.body(png);
	}

	@GetMapping(value = "{id}/boleto.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public ResponseEntity<byte[]> boletoPdf(@PathVariable Integer id,
			@RequestParam(value = "download", required = false, defaultValue = "false") boolean download) {
		byte[] pdf = service.gerarBoletoPdf(id);
		String disposition = download ? "attachment" : "inline";
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, disposition + "; filename=\"boleto-dev-" + id + ".pdf\"")
				.contentType(MediaType.APPLICATION_PDF)
				.body(pdf);
	}

	@GetMapping(value = "{id}/recibo.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public ResponseEntity<byte[]> reciboPdf(@PathVariable Integer id,
			@RequestParam(value = "download", required = false, defaultValue = "false") boolean download) {
		byte[] pdf = service.gerarReciboPdf(id);
		String disposition = download ? "attachment" : "inline";
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, disposition + "; filename=\"recibo-" + id + ".pdf\"")
				.contentType(MediaType.APPLICATION_PDF)
				.body(pdf);
	}

	@GetMapping(value = "{id}/nota-fiscal.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public ResponseEntity<byte[]> notaFiscalPdf(@PathVariable Integer id,
			@RequestParam(value = "download", required = false, defaultValue = "false") boolean download) {
		byte[] pdf = service.gerarNotaFiscalPdf(id);
		String disposition = download ? "attachment" : "inline";
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, disposition + "; filename=\"nota-fiscal-" + id + ".pdf\"")
				.contentType(MediaType.APPLICATION_PDF)
				.body(pdf);
	}
}
