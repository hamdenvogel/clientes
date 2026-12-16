package io.github.hvogel.clientes.rest;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.github.hvogel.clientes.rest.dto.RelatorioClientesResponseDTO;
import io.github.hvogel.clientes.rest.dto.RelatorioProdutosResponseDTO;
import io.github.hvogel.clientes.service.RelatorioEstatisticoService;

@RestController
@RequestMapping("/api/relatorios")
public class RelatorioEstatisticoController {

	private final RelatorioEstatisticoService service;

	public RelatorioEstatisticoController(RelatorioEstatisticoService service) {
		this.service = service;
	}

	@GetMapping("/clientes-compras")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public RelatorioClientesResponseDTO clientesCompras(
			@RequestParam(value = "inicio", required = false)
			@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
			@RequestParam(value = "fim", required = false)
			@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
		return service.clientesCompras(inicio, fim);
	}

	@GetMapping("/produtos-vendidos")
	@PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
	public RelatorioProdutosResponseDTO produtosVendidos(
			@RequestParam(value = "inicio", required = false)
			@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
			@RequestParam(value = "fim", required = false)
			@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
		return service.produtosVendidos(inicio, fim);
	}
}
