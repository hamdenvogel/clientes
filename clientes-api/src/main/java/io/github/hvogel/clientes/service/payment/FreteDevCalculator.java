package io.github.hvogel.clientes.service.payment;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

import io.github.hvogel.clientes.config.IfoodShippingProperties;
import io.github.hvogel.clientes.enums.TipoEntrega;
import io.github.hvogel.clientes.model.entity.Cliente;

/**
 * Frete + coordenadas DEV. Destino no mapa segue CEP/cidade cadastrados
 * (aproximação por faixa de CEP do Brasil), não um offset genérico da loja.
 */
public final class FreteDevCalculator {

	/** Se a loja configurada estiver mais longe que isso, a rota no mapa
	 *  usa uma loja “vizinha” ao endereço do cliente (entrega local). */
	private static final double MAX_KM_LOJA_CONFIG = 35.0;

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

		double km = estimarKm(cliente, props);
		BigDecimal frete = base.add(porKm.multiply(BigDecimal.valueOf(km))).setScale(2, RoundingMode.HALF_UP);
		if (frete.compareTo(minimo) < 0) {
			return minimo.setScale(2, RoundingMode.HALF_UP);
		}
		if (frete.compareTo(maximo) > 0) {
			return maximo.setScale(2, RoundingMode.HALF_UP);
		}
		return frete;
	}

	/** Distância estimada entre loja (mapa) e destino do cliente. */
	public static double estimarKm(Cliente cliente) {
		return estimarKm(cliente, null);
	}

	public static double estimarKm(Cliente cliente, IfoodShippingProperties props) {
		BigDecimal[] destino = coordenadasDestino(cliente, props);
		BigDecimal[] loja = coordenadasLojaParaMapa(cliente, props);
		double km = haversineKm(
				loja[0].doubleValue(), loja[1].doubleValue(),
				destino[0].doubleValue(), destino[1].doubleValue());
		if (km < 1.2) {
			return 1.2;
		}
		if (km > 18.0) {
			return 18.0;
		}
		return Math.round(km * 10.0) / 10.0;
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

	/**
	 * Loja usada no mapa: mantém a configurada se estiver perto do cliente;
	 * senão posiciona uma loja local próxima ao endereço cadastrado.
	 */
	public static BigDecimal[] coordenadasLojaParaMapa(Cliente cliente, IfoodShippingProperties props) {
		BigDecimal[] config = coordenadasLoja(props);
		BigDecimal[] destino = coordenadasDestino(cliente, props);
		double km = haversineKm(
				config[0].doubleValue(), config[1].doubleValue(),
				destino[0].doubleValue(), destino[1].doubleValue());
		if (km <= MAX_KM_LOJA_CONFIG) {
			return config;
		}
		// Loja local ~1,6 km a noroeste do destino (bairro vizinho)
		double dLat = 1.6 / 111.0;
		double dLng = -1.1 / 95.0;
		return new BigDecimal[] {
				BigDecimal.valueOf(destino[0].doubleValue() + dLat).setScale(7, RoundingMode.HALF_UP),
				BigDecimal.valueOf(destino[1].doubleValue() + dLng).setScale(7, RoundingMode.HALF_UP)
		};
	}

	/** Destino no mapa a partir do CEP/cidade/UF/endereço do cliente. */
	public static BigDecimal[] coordenadasDestino(Cliente cliente, IfoodShippingProperties props) {
		double[] base = aproximarLatLng(cliente);
		double[] jitter = microOffset(cliente);
		return new BigDecimal[] {
				BigDecimal.valueOf(base[0] + jitter[0]).setScale(7, RoundingMode.HALF_UP),
				BigDecimal.valueOf(base[1] + jitter[1]).setScale(7, RoundingMode.HALF_UP)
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
			sb.append("/").append(cliente.getUf().trim().toUpperCase(Locale.ROOT));
		}
		if (cliente.getCep() != null && !cliente.getCep().isBlank()) {
			sb.append(" CEP ").append(cliente.getCep().trim());
		}
		return sb.toString();
	}

	public static int estimarEtaMinutos(BigDecimal progressoRota) {
		return estimarEtaMinutos(progressoRota, null);
	}

	public static int estimarEtaMinutos(BigDecimal progressoRota, Integer seed) {
		BigDecimal p = progressoRota != null ? progressoRota : BigDecimal.ZERO;
		double restante = Math.max(0, 100.0 - p.doubleValue());
		double fator = 24.0 + (restante > 70 ? 6.0 : restante < 20 ? 4.0 : 0.0);
		int minutos = (int) Math.ceil(restante / 100.0 * fator);
		if (seed != null) {
			int jitter = new java.util.Random(seed).nextInt(5) - 2;
			minutos += jitter;
		}
		return Math.max(0, Math.min(48, minutos));
	}

	/**
	 * Aproximação por CEP (faixas Correios) e cidade/UF.
	 * Ex.: 72130 → Taguatinga/DF; 01310 → São Paulo/SP.
	 */
	static double[] aproximarLatLng(Cliente cliente) {
		String cep = somenteDigitos(cliente != null ? cliente.getCep() : null);
		if (cep.length() >= 5) {
			int prefix5 = Integer.parseInt(cep.substring(0, 5));
			double[] byCep = porFaixaCep(prefix5);
			if (byCep != null) {
				return byCep;
			}
		}
		double[] byCidade = porCidadeUf(cliente);
		if (byCidade != null) {
			return byCidade;
		}
		return new double[] { -23.550520, -46.633308 };
	}

	private static double[] porFaixaCep(int p5) {
		// SP capital e ABC
		if (p5 >= 1000 && p5 <= 5999) {
			return new double[] { -23.5505, -46.6333 };
		}
		if (p5 >= 6000 && p5 <= 9999) {
			return new double[] { -23.5329, -46.7916 }; // Osasco/oeste
		}
		if (p5 >= 11000 && p5 <= 11999) {
			return new double[] { -23.9608, -46.3336 }; // Santos
		}
		// RJ
		if (p5 >= 20000 && p5 <= 23799) {
			return new double[] { -22.9068, -43.1729 };
		}
		// BH
		if (p5 >= 30000 && p5 <= 34999) {
			return new double[] { -19.9167, -43.9345 };
		}
		// Salvador
		if (p5 >= 40000 && p5 <= 43999) {
			return new double[] { -12.9714, -38.5014 };
		}
		// Recife
		if (p5 >= 50000 && p5 <= 54999) {
			return new double[] { -8.0476, -34.8770 };
		}
		// Fortaleza
		if (p5 >= 60000 && p5 <= 60999) {
			return new double[] { -3.7319, -38.5267 };
		}
		// Brasília e entorno DF
		if (p5 >= 70000 && p5 <= 70999) {
			return new double[] { -15.7939, -47.8828 }; // Plano Piloto
		}
		if (p5 >= 71000 && p5 <= 71699) {
			return new double[] { -15.8330, -47.9540 }; // Sudoeste/Guará
		}
		if (p5 >= 71700 && p5 <= 71799) {
			return new double[] { -15.8600, -47.9700 }; // Núcleo Bandeirante
		}
		if (p5 >= 71800 && p5 <= 71899) {
			return new double[] { -15.8950, -48.0450 }; // Samambaia
		}
		if (p5 >= 71900 && p5 <= 71999) {
			return new double[] { -15.8400, -48.0400 }; // Águas Claras
		}
		if (p5 >= 72000 && p5 <= 72199) {
			return new double[] { -15.8330, -48.0560 }; // Taguatinga
		}
		if (p5 >= 72200 && p5 <= 72299) {
			return new double[] { -15.8000, -48.1000 }; // Ceilândia
		}
		if (p5 >= 72300 && p5 <= 72399) {
			return new double[] { -15.8950, -48.1180 }; // Samambaia sul
		}
		if (p5 >= 72400 && p5 <= 72499) {
			return new double[] { -15.9350, -47.9400 }; // Gama
		}
		if (p5 >= 72500 && p5 <= 72599) {
			return new double[] { -16.0200, -48.0500 }; // Santa Maria
		}
		if (p5 >= 72600 && p5 <= 72699) {
			return new double[] { -15.8800, -48.0800 }; // Recanto das Emas
		}
		if (p5 >= 72700 && p5 <= 72799) {
			return new double[] { -15.6500, -47.7800 }; // Brazlândia
		}
		if (p5 >= 72800 && p5 <= 72999) {
			return new double[] { -15.7600, -48.2800 }; // Águas Lindas / entorno
		}
		if (p5 >= 73000 && p5 <= 73699) {
			return new double[] { -15.6500, -47.7900 }; // Sobradinho/Planaltina
		}
		// Goiânia
		if (p5 >= 74000 && p5 <= 74999) {
			return new double[] { -16.6869, -49.2648 };
		}
		// Curitiba
		if (p5 >= 80000 && p5 <= 82999) {
			return new double[] { -25.4284, -49.2733 };
		}
		// Porto Alegre
		if (p5 >= 90000 && p5 <= 91999) {
			return new double[] { -30.0346, -51.2177 };
		}
		// Manaus
		if (p5 >= 69000 && p5 <= 69099) {
			return new double[] { -3.1190, -60.0217 };
		}
		// Belém
		if (p5 >= 66000 && p5 <= 66999) {
			return new double[] { -1.4558, -48.4902 };
		}
		return null;
	}

	private static double[] porCidadeUf(Cliente cliente) {
		if (cliente == null) {
			return null;
		}
		String cidade = normalize(cliente.getCidade());
		String uf = normalize(cliente.getUf());
		if (cidade.isEmpty() && uf.isEmpty()) {
			return null;
		}
		if (cidade.contains("taguatinga") || cidade.contains("aguas claras") || cidade.contains("ceilandia")
				|| cidade.contains("brasilia") || cidade.contains("brasília") || "df".equals(uf)) {
			if (cidade.contains("taguatinga")) {
				return new double[] { -15.8330, -48.0560 };
			}
			if (cidade.contains("aguas claras") || cidade.contains("águas claras")) {
				return new double[] { -15.8400, -48.0400 };
			}
			if (cidade.contains("ceilandia") || cidade.contains("ceilândia")) {
				return new double[] { -15.8000, -48.1000 };
			}
			return new double[] { -15.7939, -47.8828 };
		}
		if (cidade.contains("sao paulo") || cidade.contains("são paulo") || "sp".equals(uf) && cidade.isEmpty()) {
			return new double[] { -23.5505, -46.6333 };
		}
		if (cidade.contains("rio de janeiro") || ("rj".equals(uf) && cidade.contains("rio"))) {
			return new double[] { -22.9068, -43.1729 };
		}
		if (cidade.contains("belo horizonte")) {
			return new double[] { -19.9167, -43.9345 };
		}
		if (cidade.contains("goiania") || cidade.contains("goiânia")) {
			return new double[] { -16.6869, -49.2648 };
		}
		if (cidade.contains("curitiba")) {
			return new double[] { -25.4284, -49.2733 };
		}
		if (cidade.contains("porto alegre")) {
			return new double[] { -30.0346, -51.2177 };
		}
		if (cidade.contains("salvador")) {
			return new double[] { -12.9714, -38.5014 };
		}
		if (cidade.contains("fortaleza")) {
			return new double[] { -3.7319, -38.5267 };
		}
		if (cidade.contains("recife")) {
			return new double[] { -8.0476, -34.8770 };
		}
		return null;
	}

	/** Deslocamento leve (~até 400 m) para não empilhar todos no mesmo ponto. */
	private static double[] microOffset(Cliente cliente) {
		String seed = "";
		if (cliente != null) {
			seed = (cliente.getEndereco() != null ? cliente.getEndereco() : "")
					+ (cliente.getCep() != null ? cliente.getCep() : "")
					+ (cliente.getId() != null ? cliente.getId() : "");
		}
		int h = Math.abs(seed.hashCode());
		double metersN = (h % 400) - 200.0;
		double metersE = ((h / 400) % 400) - 200.0;
		return new double[] { metersN / 111000.0, metersE / 95000.0 };
	}

	private static double haversineKm(double lat1, double lng1, double lat2, double lng2) {
		double r = 6371.0;
		double dLat = Math.toRadians(lat2 - lat1);
		double dLng = Math.toRadians(lng2 - lng1);
		double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
				+ Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
						* Math.sin(dLng / 2) * Math.sin(dLng / 2);
		return 2 * r * Math.asin(Math.min(1.0, Math.sqrt(a)));
	}

	private static String somenteDigitos(String value) {
		if (value == null) {
			return "";
		}
		return value.replaceAll("\\D", "");
	}

	private static String normalize(String value) {
		if (value == null) {
			return "";
		}
		String s = value.trim().toLowerCase(Locale.ROOT);
		return java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD)
				.replaceAll("\\p{M}+", "");
	}
}
