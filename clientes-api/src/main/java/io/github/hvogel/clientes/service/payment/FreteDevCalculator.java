package io.github.hvogel.clientes.service.payment;

import java.math.BigDecimal;
import java.math.RoundingMode;

import io.github.hvogel.clientes.config.IfoodShippingProperties;
import io.github.hvogel.clientes.enums.TipoEntrega;
import io.github.hvogel.clientes.model.entity.Cliente;

/**
 * Cálculo de frete para entrega no endereço (modo desenvolvimento).
 */
public final class FreteDevCalculator {

	private FreteDevCalculator() {
	}

	public static BigDecimal calcular(TipoEntrega tipo, Cliente cliente, IfoodShippingProperties props) {
		if (tipo != TipoEntrega.ENTREGA_ENDERECO) {
			return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
		}
		BigDecimal base = props != null && props.getFreteBase() != null ? props.getFreteBase() : new BigDecimal("7.90");
		BigDecimal porKm = props != null && props.getFretePorKm() != null ? props.getFretePorKm() : new BigDecimal("1.85");
		BigDecimal minimo = props != null && props.getFreteMinimo() != null ? props.getFreteMinimo() : new BigDecimal("8.90");
		BigDecimal maximo = props != null && props.getFreteMaximo() != null ? props.getFreteMaximo() : new BigDecimal("29.90");

		double km = estimarKm(cliente);
		BigDecimal frete = base.add(porKm.multiply(BigDecimal.valueOf(km))).setScale(2, RoundingMode.HALF_UP);
		if (frete.compareTo(minimo) < 0) {
			return minimo.setScale(2, RoundingMode.HALF_UP);
		}
		if (frete.compareTo(maximo) > 0) {
			return maximo.setScale(2, RoundingMode.HALF_UP);
		}
		return frete;
	}

	/** Distância estimada a partir do CEP/cidade (2 a 12 km). */
	public static double estimarKm(Cliente cliente) {
		String seed = "";
		if (cliente != null) {
			seed = (cliente.getCep() != null ? cliente.getCep() : "")
					+ (cliente.getCidade() != null ? cliente.getCidade() : "")
					+ (cliente.getId() != null ? cliente.getId() : "");
		}
		int hash = Math.abs(seed.hashCode());
		return 2.0 + (hash % 100) / 10.0;
	}

	public static BigDecimal[] coordenadasLoja(IfoodShippingProperties props) {
		if (props != null && props.getLojaLat() != null && props.getLojaLng() != null) {
			return new BigDecimal[] { props.getLojaLat(), props.getLojaLng() };
		}
		return new BigDecimal[] {
				new BigDecimal("-23.550520"),
				new BigDecimal("-46.633308")
		};
	}

	/** Destino próximo à loja, deslocado pelo CEP do cliente. */
	public static BigDecimal[] coordenadasDestino(Cliente cliente, IfoodShippingProperties props) {
		BigDecimal[] loja = coordenadasLoja(props);
		double km = estimarKm(cliente);
		double angulo = (cliente != null && cliente.getId() != null ? cliente.getId() : 1) * 0.7;
		double dLat = (km / 111.0) * Math.cos(angulo);
		double dLng = (km / 85.0) * Math.sin(angulo);
		return new BigDecimal[] {
				loja[0].add(BigDecimal.valueOf(dLat)).setScale(7, RoundingMode.HALF_UP),
				loja[1].add(BigDecimal.valueOf(dLng)).setScale(7, RoundingMode.HALF_UP)
		};
	}

	public static String montarEndereco(Cliente cliente) {
		if (cliente == null) {
			return "";
		}
		StringBuilder sb = new StringBuilder();
		if (cliente.getEndereco() != null && !cliente.getEndereco().isBlank()) {
			sb.append(cliente.getEndereco().trim());
		}
		if (cliente.getComplemento() != null && !cliente.getComplemento().isBlank()) {
			if (sb.length() > 0) {
				sb.append(", ");
			}
			sb.append(cliente.getComplemento().trim());
		}
		if (cliente.getCidade() != null && !cliente.getCidade().isBlank()) {
			if (sb.length() > 0) {
				sb.append(" - ");
			}
			sb.append(cliente.getCidade().trim());
		}
		if (cliente.getUf() != null && !cliente.getUf().isBlank()) {
			sb.append("/").append(cliente.getUf().trim().toUpperCase());
		}
		if (cliente.getCep() != null && !cliente.getCep().isBlank()) {
			sb.append(" CEP ").append(cliente.getCep().trim());
		}
		return sb.toString();
	}

	/** ETA em minutos a partir do progresso (0–100). */
	public static int estimarEtaMinutos(BigDecimal progressoRota) {
		return estimarEtaMinutos(progressoRota, null);
	}

	/**
	 * ETA com leve variação estável (seed) para não parecer cronômetro fixo
	 * a cada atualização do mesmo progresso.
	 */
	public static int estimarEtaMinutos(BigDecimal progressoRota, Integer seed) {
		BigDecimal p = progressoRota != null ? progressoRota : BigDecimal.ZERO;
		double restante = Math.max(0, 100.0 - p.doubleValue());
		// Curva um pouco não-linear: início e fim demoram mais proporcionalmente.
		double fator = 24.0 + (restante > 70 ? 6.0 : restante < 20 ? 4.0 : 0.0);
		int minutos = (int) Math.ceil(restante / 100.0 * fator);
		if (seed != null) {
			int jitter = new java.util.Random(seed).nextInt(5) - 2; // -2..+2
			minutos += jitter;
		}
		return Math.max(0, Math.min(48, minutos));
	}
}
