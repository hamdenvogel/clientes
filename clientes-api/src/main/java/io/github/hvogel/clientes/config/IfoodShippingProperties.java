package io.github.hvogel.clientes.config;

import java.math.BigDecimal;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuração do Shipping iFood (modo desenvolvimento).
 * Com enabled=false o fluxo local de rastreio continua ativo.
 */
@Component
@ConfigurationProperties(prefix = "ifood.shipping")
public class IfoodShippingProperties {

	/** Quando true, tentará API Shipping real (requer credenciais). */
	private boolean enabled = false;

	private String clientId = "";
	private String clientSecret = "";
	private String baseUrl = "https://merchant-api.ifood.com.br";

	private String lojaNome = "Padaria Clientes Mais+";
	private BigDecimal lojaLat = new BigDecimal("-23.550520");
	private BigDecimal lojaLng = new BigDecimal("-46.633308");

	private BigDecimal freteBase = new BigDecimal("7.90");
	private BigDecimal fretePorKm = new BigDecimal("1.85");
	private BigDecimal freteMinimo = new BigDecimal("8.90");
	private BigDecimal freteMaximo = new BigDecimal("29.90");

	/** Intervalo em segundos entre avanços automáticos do rastreio local. */
	private int intervaloRastreioSegundos = 4;

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public String getClientId() {
		return clientId;
	}

	public void setClientId(String clientId) {
		this.clientId = clientId;
	}

	public String getClientSecret() {
		return clientSecret;
	}

	public void setClientSecret(String clientSecret) {
		this.clientSecret = clientSecret;
	}

	public String getBaseUrl() {
		return baseUrl;
	}

	public void setBaseUrl(String baseUrl) {
		this.baseUrl = baseUrl;
	}

	public String getLojaNome() {
		return lojaNome;
	}

	public void setLojaNome(String lojaNome) {
		this.lojaNome = lojaNome;
	}

	public BigDecimal getLojaLat() {
		return lojaLat;
	}

	public void setLojaLat(BigDecimal lojaLat) {
		this.lojaLat = lojaLat;
	}

	public BigDecimal getLojaLng() {
		return lojaLng;
	}

	public void setLojaLng(BigDecimal lojaLng) {
		this.lojaLng = lojaLng;
	}

	public BigDecimal getFreteBase() {
		return freteBase;
	}

	public void setFreteBase(BigDecimal freteBase) {
		this.freteBase = freteBase;
	}

	public BigDecimal getFretePorKm() {
		return fretePorKm;
	}

	public void setFretePorKm(BigDecimal fretePorKm) {
		this.fretePorKm = fretePorKm;
	}

	public BigDecimal getFreteMinimo() {
		return freteMinimo;
	}

	public void setFreteMinimo(BigDecimal freteMinimo) {
		this.freteMinimo = freteMinimo;
	}

	public BigDecimal getFreteMaximo() {
		return freteMaximo;
	}

	public void setFreteMaximo(BigDecimal freteMaximo) {
		this.freteMaximo = freteMaximo;
	}

	public int getIntervaloRastreioSegundos() {
		return intervaloRastreioSegundos;
	}

	public void setIntervaloRastreioSegundos(int intervaloRastreioSegundos) {
		this.intervaloRastreioSegundos = intervaloRastreioSegundos;
	}
}
