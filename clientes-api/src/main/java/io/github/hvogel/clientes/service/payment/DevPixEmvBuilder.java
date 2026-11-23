package io.github.hvogel.clientes.service.payment;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/**
 * Monta payload PIX EMV (copia-e-cola) em modo desenvolvimento.
 */
public final class DevPixEmvBuilder {

	private DevPixEmvBuilder() {
	}

	public static String build(String pixKey, String merchantName, String merchantCity,
			BigDecimal amount, String txId) {
		String key = safe(pixKey, "padaria.dev@clientes.local");
		String name = truncate(sanitize(safe(merchantName, "PADARIA CLIENTES MAIS")), 25);
		String city = truncate(sanitize(safe(merchantCity, "SAO PAULO")), 15);
		String tx = truncate(sanitize(safe(txId, "DEVTX")), 25);
		String valor = amount == null ? null
				: amount.setScale(2, RoundingMode.HALF_UP).toPlainString();

		StringBuilder gui = new StringBuilder();
		gui.append(tlv("00", "BR.GOV.BCB.PIX"));
		gui.append(tlv("01", key));

		StringBuilder payload = new StringBuilder();
		payload.append(tlv("00", "01"));
		payload.append(tlv("26", gui.toString()));
		payload.append(tlv("52", "0000"));
		payload.append(tlv("53", "986"));
		if (valor != null) {
			payload.append(tlv("54", valor));
		}
		payload.append(tlv("58", "BR"));
		payload.append(tlv("59", name));
		payload.append(tlv("60", city));
		payload.append(tlv("62", tlv("05", tx)));

		String semCrc = payload.toString() + "6304";
		String crc = crc16(semCrc);
		return semCrc + crc;
	}

	private static String tlv(String id, String value) {
		return id + String.format(Locale.ROOT, "%02d", value.length()) + value;
	}

	private static String sanitize(String value) {
		return value.replaceAll("[^A-Za-z0-9 @._-]", "").trim().toUpperCase(Locale.ROOT);
	}

	private static String safe(String value, String fallback) {
		return value == null || value.isBlank() ? fallback : value.trim();
	}

	private static String truncate(String value, int max) {
		if (value.length() <= max) {
			return value;
		}
		return value.substring(0, max);
	}

	/** CRC16-CCITT (0x1021), init 0xFFFF — padrão BR Code. */
	static String crc16(String payload) {
		int crc = 0xFFFF;
		for (int i = 0; i < payload.length(); i++) {
			crc ^= payload.charAt(i) << 8;
			for (int j = 0; j < 8; j++) {
				if ((crc & 0x8000) != 0) {
					crc = (crc << 1) ^ 0x1021;
				} else {
					crc <<= 1;
				}
				crc &= 0xFFFF;
			}
		}
		return String.format(Locale.ROOT, "%04X", crc);
	}
}
