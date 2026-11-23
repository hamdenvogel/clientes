package io.github.hvogel.clientes.util;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import io.github.hvogel.clientes.enums.StatusProduto;
import io.github.hvogel.clientes.model.entity.Produto;

public final class ProdutoDisponibilidade {

	private static final ZoneId ZONE_BR = ZoneId.of("America/Sao_Paulo");
	private static final DateTimeFormatter FMT_ESTREIA =
			DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");

	private ProdutoDisponibilidade() {
	}

	public static StatusProduto statusOf(Produto produto) {
		if (produto == null || produto.getStatus() == null) {
			return StatusProduto.DISPONIVEL;
		}
		return produto.getStatus();
	}

	public static boolean isDescontinuado(Produto produto) {
		return statusOf(produto) == StatusProduto.DESCONTINUADO;
	}

	/** Visível no cardápio (descontinuados ficam ocultos). */
	public static boolean visivelNoCardapio(Produto produto) {
		return !isDescontinuado(produto);
	}

	/**
	 * Pode ser ofertado como prato do dia / venda imediata.
	 * Estreia futura e status de indisponibilidade bloqueiam.
	 */
	public static boolean disponivelParaOferta(Produto produto) {
		StatusProduto status = statusOf(produto);
		if (status == StatusProduto.DESCONTINUADO
				|| status == StatusProduto.ESGOTADO
				|| status == StatusProduto.INDISPONIVEL) {
			return false;
		}
		if (status == StatusProduto.ESTREIA) {
			return !estreiaFutura(produto);
		}
		return true;
	}

	public static boolean estreiaFutura(Produto produto) {
		if (statusOf(produto) != StatusProduto.ESTREIA) {
			return false;
		}
		LocalDateTime data = produto.getDataEstreia();
		if (data == null) {
			return true;
		}
		return data.isAfter(LocalDateTime.now(ZONE_BR));
	}

	public static String labelStatus(StatusProduto status) {
		if (status == null) {
			return "Disponível";
		}
		switch (status) {
		case ESGOTADO:
			return "Esgotado";
		case INDISPONIVEL:
			return "Indisponível";
		case DESCONTINUADO:
			return "Não trabalhamos mais";
		case ESTREIA:
			return "Estreia";
		case DISPONIVEL:
		default:
			return "Disponível";
		}
	}

	public static String mensagemEstreia(Produto produto) {
		if (statusOf(produto) != StatusProduto.ESTREIA) {
			return null;
		}
		LocalDateTime data = produto.getDataEstreia();
		if (data == null) {
			return "Estreia em breve — data a confirmar.";
		}
		if (estreiaFutura(produto)) {
			return "Estreia em " + data.format(FMT_ESTREIA) + ".";
		}
		return "Estreia liberada desde " + data.format(FMT_ESTREIA) + ".";
	}

	public static String mensagemVagaPratoDoDia(Produto produto) {
		StatusProduto status = statusOf(produto);
		switch (status) {
		case ESGOTADO:
			return "Produto esgotado — dia disponível para o prato do dia.";
		case INDISPONIVEL:
			return "Produto indisponível — dia disponível para o prato do dia.";
		case DESCONTINUADO:
			return "Produto descontinuado — dia disponível para o prato do dia.";
		case ESTREIA:
			if (estreiaFutura(produto)) {
				return "Produto em estreia futura — " + mensagemEstreia(produto)
						+ " Dia disponível para o prato do dia até a liberação.";
			}
			return null;
		default:
			return null;
		}
	}
}
