package io.github.hvogel.clientes.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import io.github.hvogel.clientes.model.repository.EncomendaRepository;
import io.github.hvogel.clientes.model.repository.ItemEncomendaRepository;
import io.github.hvogel.clientes.rest.dto.RelatorioClienteCompraDTO;
import io.github.hvogel.clientes.rest.dto.RelatorioClientesResponseDTO;
import io.github.hvogel.clientes.rest.dto.RelatorioKpisDTO;
import io.github.hvogel.clientes.rest.dto.RelatorioProdutoVendidoDTO;
import io.github.hvogel.clientes.rest.dto.RelatorioProdutosResponseDTO;
import io.github.hvogel.clientes.rest.dto.RelatorioSerieTemporalDTO;
import io.github.hvogel.clientes.service.RelatorioEstatisticoService;

@Service
public class RelatorioEstatisticoServiceImpl implements RelatorioEstatisticoService {

	private final EncomendaRepository encomendaRepository;
	private final ItemEncomendaRepository itemEncomendaRepository;

	public RelatorioEstatisticoServiceImpl(EncomendaRepository encomendaRepository,
			ItemEncomendaRepository itemEncomendaRepository) {
		this.encomendaRepository = encomendaRepository;
		this.itemEncomendaRepository = itemEncomendaRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public RelatorioClientesResponseDTO clientesCompras(LocalDate inicio, LocalDate fim) {
		Periodo p = validarPeriodo(inicio, fim);
		RelatorioClientesResponseDTO resp = new RelatorioClientesResponseDTO();
		resp.setInicio(p.inicio);
		resp.setFim(p.fim);

		List<Object[]> rows = encomendaRepository.agregadosClientesCompras(p.inicioDt, p.fimExclusiveDt);
		List<RelatorioClienteCompraDTO> itens = new ArrayList<>(rows.size());
		long pedidos = 0L;
		BigDecimal faturamento = BigDecimal.ZERO;

		for (Object[] row : rows) {
			Long qtd = toLong(row[3]);
			BigDecimal total = toBigDecimal(row[4]);
			itens.add(new RelatorioClienteCompraDTO(
					toInteger(row[0]),
					(String) row[1],
					(String) row[2],
					qtd,
					total,
					toLocalDateTime(row[5]),
					toLocalDateTime(row[6])));
			pedidos += qtd != null ? qtd : 0L;
			faturamento = faturamento.add(total != null ? total : BigDecimal.ZERO);
		}

		RelatorioKpisDTO kpis = new RelatorioKpisDTO();
		kpis.setClientesUnicos((long) itens.size());
		kpis.setPedidos(pedidos);
		kpis.setFaturamento(faturamento.setScale(2, RoundingMode.HALF_UP));
		kpis.setTicketMedio(pedidos > 0
				? faturamento.divide(BigDecimal.valueOf(pedidos), 2, RoundingMode.HALF_UP)
				: BigDecimal.ZERO.setScale(2));
		resp.setKpis(kpis);
		resp.setItens(itens);
		resp.setSerieTemporal(carregarSerie(p));
		return resp;
	}

	@Override
	@Transactional(readOnly = true)
	public RelatorioProdutosResponseDTO produtosVendidos(LocalDate inicio, LocalDate fim) {
		Periodo p = validarPeriodo(inicio, fim);
		RelatorioProdutosResponseDTO resp = new RelatorioProdutosResponseDTO();
		resp.setInicio(p.inicio);
		resp.setFim(p.fim);

		List<Object[]> rows = itemEncomendaRepository.agregadosProdutosVendidos(p.inicioDt, p.fimExclusiveDt);
		List<RelatorioProdutoVendidoDTO> itens = new ArrayList<>(rows.size());
		long unidades = 0L;
		long pedidosDistintosApprox = 0L;
		BigDecimal faturamento = BigDecimal.ZERO;

		for (Object[] row : rows) {
			Long unid = toLong(row[3]);
			BigDecimal fat = toBigDecimal(row[4]);
			Long qtdPed = toLong(row[5]);
			itens.add(new RelatorioProdutoVendidoDTO(
					toInteger(row[0]),
					(String) row[1],
					(String) row[2],
					unid,
					fat,
					qtdPed));
			unidades += unid != null ? unid : 0L;
			pedidosDistintosApprox += qtdPed != null ? qtdPed : 0L;
			faturamento = faturamento.add(fat != null ? fat : BigDecimal.ZERO);
		}

		RelatorioKpisDTO kpis = new RelatorioKpisDTO();
		kpis.setProdutosDistintos((long) itens.size());
		kpis.setUnidadesVendidas(unidades);
		kpis.setPedidos(pedidosDistintosApprox);
		kpis.setFaturamento(faturamento.setScale(2, RoundingMode.HALF_UP));
		kpis.setTicketMedio(unidades > 0
				? faturamento.divide(BigDecimal.valueOf(unidades), 2, RoundingMode.HALF_UP)
				: BigDecimal.ZERO.setScale(2));
		resp.setKpis(kpis);
		resp.setItens(itens);
		resp.setSerieTemporal(carregarSerie(p));
		return resp;
	}

	private List<RelatorioSerieTemporalDTO> carregarSerie(Periodo p) {
		long dias = ChronoUnit.DAYS.between(p.inicio, p.fim) + 1;
		List<Object[]> rows = dias > 62
				? encomendaRepository.serieTemporalMensal(p.inicioDt, p.fimExclusiveDt)
				: encomendaRepository.serieTemporalDiaria(p.inicioDt, p.fimExclusiveDt);
		List<RelatorioSerieTemporalDTO> serie = new ArrayList<>(rows.size());
		for (Object[] row : rows) {
			serie.add(new RelatorioSerieTemporalDTO(
					row[0] != null ? String.valueOf(row[0]) : "",
					toLong(row[1]),
					toBigDecimal(row[2])));
		}
		return serie;
	}

	private Periodo validarPeriodo(LocalDate inicio, LocalDate fim) {
		LocalDate hoje = LocalDate.now();
		LocalDate ini = inicio != null ? inicio : hoje.minusDays(29);
		LocalDate fimOk = fim != null ? fim : hoje;
		if (fimOk.isBefore(ini)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Data final não pode ser anterior à data inicial.");
		}
		if (ChronoUnit.DAYS.between(ini, fimOk) > 366) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Período máximo permitido: 366 dias.");
		}
		return new Periodo(ini, fimOk,
				ini.atStartOfDay(),
				fimOk.plusDays(1).atStartOfDay());
	}

	private static Integer toInteger(Object value) {
		if (value == null) {
			return null;
		}
		if (value instanceof Number n) {
			return n.intValue();
		}
		return Integer.valueOf(value.toString());
	}

	private static Long toLong(Object value) {
		if (value == null) {
			return 0L;
		}
		if (value instanceof Number n) {
			return n.longValue();
		}
		return Long.valueOf(value.toString());
	}

	private static BigDecimal toBigDecimal(Object value) {
		if (value == null) {
			return BigDecimal.ZERO;
		}
		if (value instanceof BigDecimal bd) {
			return bd;
		}
		if (value instanceof Number n) {
			return BigDecimal.valueOf(n.doubleValue());
		}
		return new BigDecimal(value.toString());
	}

	private static LocalDateTime toLocalDateTime(Object value) {
		if (value == null) {
			return null;
		}
		if (value instanceof LocalDateTime ldt) {
			return ldt;
		}
		if (value instanceof Timestamp ts) {
			return ts.toLocalDateTime();
		}
		if (value instanceof java.util.Date d) {
			return new Timestamp(d.getTime()).toLocalDateTime();
		}
		return LocalDateTime.parse(value.toString());
	}

	private static final class Periodo {
		private final LocalDate inicio;
		private final LocalDate fim;
		private final LocalDateTime inicioDt;
		private final LocalDateTime fimExclusiveDt;

		private Periodo(LocalDate inicio, LocalDate fim, LocalDateTime inicioDt, LocalDateTime fimExclusiveDt) {
			this.inicio = inicio;
			this.fim = fim;
			this.inicioDt = inicioDt;
			this.fimExclusiveDt = fimExclusiveDt;
		}
	}
}
