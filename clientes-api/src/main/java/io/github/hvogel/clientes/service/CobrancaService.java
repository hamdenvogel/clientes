package io.github.hvogel.clientes.service;

import java.util.List;
import java.util.Optional;

import io.github.hvogel.clientes.enums.MeioPagamento;
import io.github.hvogel.clientes.model.entity.Cobranca;
import io.github.hvogel.clientes.model.entity.Encomenda;

public interface CobrancaService {

	Cobranca gerarParaEncomendaFechada(Encomenda encomenda);

	/** Gera cobrança com frete (itens + frete). Preferir este método após definir a entrega. */
	Cobranca gerarParaEncomendaFechada(Encomenda encomenda, java.math.BigDecimal frete);

	Optional<Cobranca> obterPorId(Integer id);

	Optional<Cobranca> obterPorEncomenda(Integer encomendaId);

	List<Cobranca> obterTodos();

	Cobranca confirmarPagamento(Integer cobrancaId, MeioPagamento meio);

	byte[] gerarPixQrPng(Integer cobrancaId);

	byte[] gerarBoletoBarcodePng(Integer cobrancaId);

	byte[] gerarBoletoPdf(Integer cobrancaId);

	/** Recibo/comprovante de pagamento (modo desenvolvimento). */
	byte[] gerarReciboPdf(Integer cobrancaId);

	/** Nota fiscal simplificada (modo desenvolvimento). */
	byte[] gerarNotaFiscalPdf(Integer cobrancaId);
}
