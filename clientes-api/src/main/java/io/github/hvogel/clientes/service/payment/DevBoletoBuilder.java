package io.github.hvogel.clientes.service.payment;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

/**
 * Gera linha digitável e código de barras no formato boleto (modo desenvolvimento).
 */
public final class DevBoletoBuilder {

	private static final LocalDate BASE_FACTOR = LocalDate.of(1997, 10, 7);

	private DevBoletoBuilder() {
	}

	public record BoletoDev(String codigoBarras, String linhaDigitavel) {
	}

	public static BoletoDev build(Integer cobrancaSeed, BigDecimal valor, LocalDate vencimento) {
		int seed = cobrancaSeed == null ? 1 : Math.abs(cobrancaSeed);
		String banco = "237"; // Bradesco (apenas demonstração)
		String moeda = "9";
		String fator = String.format(Locale.ROOT, "%04d", fatorVencimento(vencimento));
		String valorDoc = String.format(Locale.ROOT, "%010d",
				valor.setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValue());

		// Campo livre (25 dígitos)
		String campoLivre = String.format(Locale.ROOT, "%025d", (long) seed * 137 + 20261118L).substring(0, 25);

		String semDv = banco + moeda + fator + valorDoc + campoLivre;
		String dv = String.valueOf(modulo11(semDv));
		String codigoBarras = banco + moeda + dv + fator + valorDoc + campoLivre;

		String campo1 = banco + moeda + campoLivre.substring(0, 5);
		String campo2 = campoLivre.substring(5, 15);
		String campo3 = campoLivre.substring(15, 25);
		String linha = formatCampo(campo1) + " "
				+ formatCampo(campo2) + " "
				+ formatCampo(campo3) + " "
				+ dv + " "
				+ fator + valorDoc;

		return new BoletoDev(codigoBarras, linha);
	}

	private static int fatorVencimento(LocalDate vencimento) {
		LocalDate data = vencimento != null ? vencimento : LocalDate.now().plusDays(3);
		long dias = ChronoUnit.DAYS.between(BASE_FACTOR, data);
		if (dias < 1000) {
			dias = 1000 + (dias % 9000);
		}
		return (int) (dias % 10000);
	}

	private static String formatCampo(String campo) {
		String comDv = campo + modulo10(campo);
		if (comDv.length() <= 5) {
			return comDv;
		}
		return comDv.substring(0, 5) + "." + comDv.substring(5);
	}

	static int modulo10(String numero) {
		int soma = 0;
		int peso = 2;
		for (int i = numero.length() - 1; i >= 0; i--) {
			int prod = Character.getNumericValue(numero.charAt(i)) * peso;
			soma += prod > 9 ? prod - 9 : prod;
			peso = peso == 2 ? 1 : 2;
		}
		int resto = soma % 10;
		return resto == 0 ? 0 : 10 - resto;
	}

	static int modulo11(String numero) {
		int soma = 0;
		int peso = 2;
		for (int i = numero.length() - 1; i >= 0; i--) {
			soma += Character.getNumericValue(numero.charAt(i)) * peso;
			peso = peso == 9 ? 2 : peso + 1;
		}
		int resto = soma % 11;
		int dv = 11 - resto;
		if (dv == 0 || dv == 10 || dv == 11) {
			return 1;
		}
		return dv;
	}
}
