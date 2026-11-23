package io.github.hvogel.clientes.service.impl;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;

import io.github.hvogel.clientes.enums.MeioPagamento;
import io.github.hvogel.clientes.enums.StatusCobranca;
import io.github.hvogel.clientes.enums.StatusEncomenda;
import io.github.hvogel.clientes.model.entity.Cobranca;
import io.github.hvogel.clientes.model.entity.Encomenda;
import io.github.hvogel.clientes.model.repository.CobrancaRepository;
import io.github.hvogel.clientes.service.CobrancaService;
import io.github.hvogel.clientes.service.payment.DevBarcodeImageService;
import io.github.hvogel.clientes.service.payment.DevBoletoBuilder;
import io.github.hvogel.clientes.service.payment.DevPixEmvBuilder;
import io.github.hvogel.clientes.util.Messages;

@Service
public class CobrancaServiceImpl implements CobrancaService {

	private final CobrancaRepository repository;
	private final DevBarcodeImageService barcodeImageService;

	@Value("${payments.dev.pix-key:padaria.dev@clientes.local}")
	private String pixKey;

	@Value("${payments.dev.beneficiario-nome:Padaria Clientes Mais+}")
	private String beneficiarioNome;

	@Value("${payments.dev.beneficiario-cidade:SAO PAULO}")
	private String beneficiarioCidade;

	@Value("${payments.dev.vencimento-dias:3}")
	private int vencimentoDias;

	public CobrancaServiceImpl(CobrancaRepository repository, DevBarcodeImageService barcodeImageService) {
		this.repository = repository;
		this.barcodeImageService = barcodeImageService;
	}

	@Override
	@Transactional
	public Cobranca gerarParaEncomendaFechada(Encomenda encomenda) {
		return gerarParaEncomendaFechada(encomenda, BigDecimal.ZERO);
	}

	@Override
	@Transactional
	public Cobranca gerarParaEncomendaFechada(Encomenda encomenda, BigDecimal frete) {
		if (encomenda == null || encomenda.getId() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Encomenda inválida para cobrança.");
		}
		if (encomenda.getStatus() != StatusEncomenda.FECHADA) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Cobrança só é gerada quando a encomenda está FECHADA.");
		}
		if (encomenda.getCliente() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Encomenda sem cliente associado.");
		}
		Optional<Cobranca> existente = repository.findByEncomendaId(encomenda.getId());
		if (existente.isPresent()) {
			return existente.get();
		}

		BigDecimal valorItens = encomenda.getTotal() != null ? encomenda.getTotal() : BigDecimal.ZERO;
		BigDecimal valorFrete = frete != null ? frete : BigDecimal.ZERO;
		if (valorFrete.compareTo(BigDecimal.ZERO) < 0) {
			valorFrete = BigDecimal.ZERO;
		}
		BigDecimal valor = valorItens.add(valorFrete);
		if (valor.compareTo(BigDecimal.ZERO) <= 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Não é possível gerar cobrança com total zerado.");
		}

		LocalDate vencimento = LocalDate.now().plusDays(Math.max(1, vencimentoDias));
		String txId = ("DEV" + encomenda.getId() + UUID.randomUUID().toString().replace("-", ""))
				.substring(0, 25).toUpperCase(Locale.ROOT);

		Cobranca cobranca = new Cobranca();
		cobranca.setEncomenda(encomenda);
		cobranca.setCliente(encomenda.getCliente());
		cobranca.setValorItens(valorItens);
		cobranca.setValorFrete(valorFrete);
		cobranca.setValor(valor);
		cobranca.setVencimento(vencimento);
		cobranca.setStatus(StatusCobranca.PENDENTE);
		cobranca.setPixTxId(txId);
		cobranca.setPixPayload(DevPixEmvBuilder.build(pixKey, beneficiarioNome, beneficiarioCidade, valor, txId));
		String obsFrete = valorFrete.compareTo(BigDecimal.ZERO) > 0
				? " (itens + frete " + valorFrete + ")"
				: " (retirada na loja, sem frete)";
		cobranca.setObservacao("Cobrança ao fechar encomenda #" + encomenda.getId() + obsFrete);

		cobranca = repository.save(cobranca);

		DevBoletoBuilder.BoletoDev boleto = DevBoletoBuilder.build(cobranca.getId(), valor, vencimento);
		cobranca.setCodigoBarras(boleto.codigoBarras());
		cobranca.setLinhaDigitavel(boleto.linhaDigitavel());
		return repository.save(cobranca);
	}

	@Override
	public Optional<Cobranca> obterPorId(Integer id) {
		return repository.findById(id);
	}

	@Override
	public Optional<Cobranca> obterPorEncomenda(Integer encomendaId) {
		return repository.findByEncomendaId(encomendaId);
	}

	@Override
	public List<Cobranca> obterTodos() {
		return repository.findAllByOrderByCriadoEmDesc();
	}

	@Override
	@Transactional
	public Cobranca confirmarPagamento(Integer cobrancaId, MeioPagamento meio) {
		if (meio == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe o meio: BOLETO ou PIX.");
		}
		Cobranca cobranca = repository.findById(cobrancaId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, Messages.COBRANCA_NAO_ENCONTRADA));
		if (cobranca.getStatus() == StatusCobranca.PAGA) {
			return cobranca;
		}
		if (cobranca.getStatus() == StatusCobranca.CANCELADA) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cobrança cancelada não pode ser paga.");
		}
		cobranca.setStatus(StatusCobranca.PAGA);
		cobranca.setMeioPagamento(meio);
		cobranca.setPagoEm(LocalDateTime.now());
		cobranca.setObservacao("Pagamento confirmado via " + meio.name() + ".");
		return repository.save(cobranca);
	}

	@Override
	public byte[] gerarPixQrPng(Integer cobrancaId) {
		Cobranca cobranca = obterOuFalhar(cobrancaId);
		return barcodeImageService.qrCodePng(cobranca.getPixPayload(), 320);
	}

	@Override
	public byte[] gerarBoletoBarcodePng(Integer cobrancaId) {
		Cobranca cobranca = obterOuFalhar(cobrancaId);
		return barcodeImageService.barcodePng(cobranca.getCodigoBarras(), 420, 90);
	}

	@Override
	public byte[] gerarBoletoPdf(Integer cobrancaId) {
		Cobranca cobranca = obterOuFalhar(cobrancaId);
		try {
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			Document document = new Document();
			PdfWriter.getInstance(document, baos);
			document.open();

			Font title = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
			Font normal = FontFactory.getFont(FontFactory.HELVETICA, 10);

			document.add(new Paragraph("Boleto — Clientes Mais+", title));
			document.add(new Paragraph(" "));
			document.add(new Paragraph("Cobrança #" + cobranca.getId(), normal));
			document.add(new Paragraph("Encomenda #" + cobranca.getEncomenda().getId(), normal));
			document.add(new Paragraph("Cliente: " + cobranca.getCliente().getNome(), normal));
			document.add(new Paragraph("CPF: " + nullSafe(cobranca.getCliente().getCpf()), normal));
			document.add(new Paragraph("Valor: R$ " + cobranca.getValor().toPlainString(), normal));
			document.add(new Paragraph("Vencimento: "
					+ cobranca.getVencimento().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), normal));
			document.add(new Paragraph("Status: " + cobranca.getStatus(), normal));
			document.add(new Paragraph(" "));
			document.add(new Paragraph("Linha digitável:", normal));
			document.add(new Paragraph(cobranca.getLinhaDigitavel(),
					FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11)));
			document.add(new Paragraph(" "));
			document.add(new Paragraph("Código de barras: " + cobranca.getCodigoBarras(), normal));

			byte[] barcode = barcodeImageService.barcodePng(cobranca.getCodigoBarras(), 420, 90);
			Image img = Image.getInstance(barcode);
			img.scaleAbsolute(420, 90);
			document.add(img);

			document.add(new Paragraph(" "));
			document.add(new Paragraph("Este documento é exclusivo para prova de conceito.", normal));
			document.close();
			return baos.toByteArray();
		} catch (Exception e) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
					"Falha ao gerar PDF do boleto DEV.");
		}
	}

	@Override
	public byte[] gerarReciboPdf(Integer cobrancaId) {
		Cobranca cobranca = exigirPaga(cobrancaId);
		try {
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			Document document = new Document();
			PdfWriter.getInstance(document, baos);
			document.open();

			Font title = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
			Font subtitle = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
			Font normal = FontFactory.getFont(FontFactory.HELVETICA, 10);
			Font small = FontFactory.getFont(FontFactory.HELVETICA, 8);

			document.add(new Paragraph("RECIBO DE PAGAMENTO", title));
			document.add(new Paragraph("Clientes Mais+ — Padaria", subtitle));
			document.add(new Paragraph(" "));
			document.add(new Paragraph("Comprovante #" + cobranca.getId()
					+ " · Encomenda #" + cobranca.getEncomenda().getId(), normal));
			document.add(new Paragraph(" "));
			document.add(new Paragraph("Recebemos de: " + cobranca.getCliente().getNome(), normal));
			document.add(new Paragraph("CPF/CNPJ: " + nullSafe(cobranca.getCliente().getCpf()), normal));
			document.add(new Paragraph(" "));
			document.add(new Paragraph("Valor dos itens: R$ "
					+ (cobranca.getValorItens() != null ? cobranca.getValorItens() : cobranca.getValor()).toPlainString(),
					normal));
			document.add(new Paragraph("Frete: R$ "
					+ (cobranca.getValorFrete() != null ? cobranca.getValorFrete() : java.math.BigDecimal.ZERO)
							.toPlainString(),
					normal));
			document.add(new Paragraph("TOTAL PAGO: R$ " + cobranca.getValor().toPlainString(), subtitle));
			document.add(new Paragraph(" "));
			document.add(new Paragraph("Meio: " + (cobranca.getMeioPagamento() != null
					? cobranca.getMeioPagamento().name()
					: "—"), normal));
			document.add(new Paragraph("Pago em: "
					+ (cobranca.getPagoEm() != null
							? cobranca.getPagoEm().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
							: "—"),
					normal));
			if (cobranca.getPixTxId() != null && cobranca.getMeioPagamento() == MeioPagamento.PIX) {
				document.add(new Paragraph("Autenticação PIX (txId): " + cobranca.getPixTxId(), normal));
			}
			document.add(new Paragraph(" "));
			document.add(new Paragraph(
					"Declaramos o recebimento do valor acima referente à encomenda informada.", normal));
			document.add(new Paragraph(" "));
			document.add(new Paragraph("________________________________", normal));
			document.add(new Paragraph("Padaria Clientes Mais+", small));
			document.add(new Paragraph(" "));
			document.add(new Paragraph("Documento gerado em modo desenvolvimento (sem validade fiscal).", small));
			document.close();
			return baos.toByteArray();
		} catch (ResponseStatusException e) {
			throw e;
		} catch (Exception e) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Falha ao gerar recibo.");
		}
	}

	@Override
	public byte[] gerarNotaFiscalPdf(Integer cobrancaId) {
		Cobranca cobranca = exigirPaga(cobrancaId);
		try {
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			Document document = new Document();
			PdfWriter.getInstance(document, baos);
			document.open();

			Font title = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
			Font normal = FontFactory.getFont(FontFactory.HELVETICA, 10);
			Font small = FontFactory.getFont(FontFactory.HELVETICA, 8);
			String chave = montarChaveNfeMock(cobranca.getId(), cobranca.getEncomenda().getId());
			String numero = String.format("%06d", cobranca.getId());
			String serie = "1";

			document.add(new Paragraph("NOTA FISCAL DE CONSUMIDOR ELETRÔNICA — NFC-e (MODELO)", title));
			document.add(new Paragraph("Ambiente de desenvolvimento — sem transmissão à SEFAZ", small));
			document.add(new Paragraph(" "));
			document.add(new Paragraph("Emitente: Padaria Clientes Mais+", normal));
			document.add(new Paragraph("CNPJ: 00.000.000/0001-00  ·  IE: ISENTO", normal));
			document.add(new Paragraph(" "));
			document.add(new Paragraph("NFC-e nº " + numero + "  Série " + serie, normal));
			document.add(new Paragraph("Chave de acesso (mock):", normal));
			document.add(new Paragraph(chave, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9)));
			document.add(new Paragraph(" "));
			document.add(new Paragraph("Destinatário: " + cobranca.getCliente().getNome(), normal));
			document.add(new Paragraph("CPF: " + nullSafe(cobranca.getCliente().getCpf()), normal));
			document.add(new Paragraph(" "));
			document.add(new Paragraph("Descrição", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10)));
			document.add(new Paragraph("Encomenda #" + cobranca.getEncomenda().getId()
					+ " — produtos da padaria", normal));
			document.add(new Paragraph("Itens: R$ "
					+ (cobranca.getValorItens() != null ? cobranca.getValorItens() : cobranca.getValor()).toPlainString(),
					normal));
			document.add(new Paragraph("Frete / entrega: R$ "
					+ (cobranca.getValorFrete() != null ? cobranca.getValorFrete() : java.math.BigDecimal.ZERO)
							.toPlainString(),
					normal));
			document.add(new Paragraph(" "));
			document.add(new Paragraph("VALOR TOTAL DA NOTA: R$ " + cobranca.getValor().toPlainString(),
					FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12)));
			document.add(new Paragraph("Forma de pagamento: "
					+ (cobranca.getMeioPagamento() != null ? cobranca.getMeioPagamento().name() : "—"), normal));
			document.add(new Paragraph("Emissão: "
					+ (cobranca.getPagoEm() != null
							? cobranca.getPagoEm().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
							: LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))),
					normal));
			document.add(new Paragraph(" "));
			document.add(new Paragraph(
					"Consulta pela chave (mock): https://www.nfe.fazenda.gov.br — documento ilustrativo.", small));
			document.add(new Paragraph(
					"Esta NFC-e é gerada localmente para demonstração e não possui valor fiscal.", small));
			document.close();
			return baos.toByteArray();
		} catch (ResponseStatusException e) {
			throw e;
		} catch (Exception e) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Falha ao gerar nota fiscal.");
		}
	}

	private Cobranca exigirPaga(Integer id) {
		Cobranca cobranca = obterOuFalhar(id);
		if (cobranca.getStatus() != StatusCobranca.PAGA) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Recibo e nota fiscal só estão disponíveis após o pagamento.");
		}
		return cobranca;
	}

	private String montarChaveNfeMock(Integer cobrancaId, Integer encomendaId) {
		String base = String.format("5300%014d%02d%06d%09d",
				Math.abs((cobrancaId != null ? cobrancaId : 0) * 97L + 12345678901234L) % 100000000000000L,
				1,
				cobrancaId != null ? cobrancaId : 0,
				encomendaId != null ? encomendaId : 0);
		String digits = (base + "000000000000000000000000000000000000000000").substring(0, 43);
		int dv = 0;
		for (int i = 0; i < digits.length(); i++) {
			dv = (dv + Character.getNumericValue(digits.charAt(i)) * (i % 9 + 2)) % 11;
		}
		dv = dv < 2 ? 0 : 11 - dv;
		return digits + dv;
	}

	private Cobranca obterOuFalhar(Integer id) {
		return repository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, Messages.COBRANCA_NAO_ENCONTRADA));
	}

	private String nullSafe(String value) {
		return value == null ? "—" : value;
	}
}
