package io.github.hvogel.clientes.service.payment;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

import org.springframework.stereotype.Service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.oned.Code128Writer;

@Service
public class DevBarcodeImageService {

	public byte[] qrCodePng(String payload, int size) {
		try {
			Map<EncodeHintType, Object> hints = new HashMap<>();
			hints.put(EncodeHintType.MARGIN, 1);
			BitMatrix matrix = new QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, size, size, hints);
			return toPng(matrix);
		} catch (Exception e) {
			throw new IllegalStateException("Falha ao gerar QR Code PIX (DEV).", e);
		}
	}

	public byte[] barcodePng(String codigoBarras, int width, int height) {
		try {
			BitMatrix matrix = new Code128Writer().encode(codigoBarras, BarcodeFormat.CODE_128, width, height);
			return toPng(matrix);
		} catch (Exception e) {
			throw new IllegalStateException("Falha ao gerar código de barras do boleto (DEV).", e);
		}
	}

	private byte[] toPng(BitMatrix matrix) throws Exception {
		BufferedImage image = MatrixToImageWriter.toBufferedImage(matrix);
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		ImageIO.write(image, "PNG", baos);
		return baos.toByteArray();
	}
}
