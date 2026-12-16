package io.github.hvogel.clientes.config;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * Catálogo estático do cardápio natalino (itens avulsos + kits).
 * Imagens em {@code classpath:seed/natalinos/{imagePrefix}-*.jpg}.
 */
public final class NatalinosCatalogo {

	public static final String CAT_CARNES = "Carnes Natalinas";
	public static final String CAT_ACOMP = "Acompanhamentos Natalinos";
	public static final String CAT_DOCES = "Doces Natalinos";
	public static final String CAT_SALGADOS = "Salgados Natalinos";
	public static final String CAT_KITS = "Kits Natalinos";

	private NatalinosCatalogo() {
	}

	/**
	 * @param codigoReferencia código do flyer (ex.: 635)
	 * @param detalhes ingredientes, opções de tamanho/sabor ou composição do kit
	 * @param servePessoas pessoas aproximadas (kits); null nos demais
	 * @param imagePrefix prefixo dos arquivos em seed/natalinos
	 */
	public record SeedItem(String descricao, String categoria, String tamanho, String sabor, BigDecimal preco,
			Integer estoque, String codigoReferencia, String detalhes, Integer servePessoas, boolean kit,
			String imagePrefix) {
	}

	public static Set<String> categorias() {
		return Set.of(CAT_CARNES, CAT_ACOMP, CAT_DOCES, CAT_SALGADOS, CAT_KITS);
	}

	public static boolean isCategoriaNatalina(String categoria) {
		if (categoria == null || categoria.isBlank()) {
			return false;
		}
		String c = categoria.trim().toLowerCase();
		return c.contains("natal") || categorias().contains(categoria.trim());
	}

	public static List<SeedItem> catalogoCompleto() {
		return List.of(
				// —— Carnes ——
				item("Peru de Natal Sadia", CAT_CARNES, "UN", null, "379.00", 12, "635",
						"Acompanhado de deliciosa farofa da casa e decorado com frutas.", null, false, "peru-natal"),
				item("Fiesta ou Chester", CAT_CARNES, "UN", "Fiesta ou Chester", "349.00", 15, "636",
						"Ave natalina — escolha Fiesta ou Chester no pedido.", null, false, "fiesta-chester"),
				item("Tender (tipo bola)", CAT_CARNES, "UN", null, "199.00", 20, "637",
						"Tender tipo bola, pronto para a ceia.", null, false, "tender"),
				item("Lombo assado com abacaxi", CAT_CARNES, "UN", null, "199.00", 18, "922",
						"Lombo assado acompanhado de abacaxi.", null, false, "lombo-abacaxi"),
				item("Pernil assado", CAT_CARNES, "UN", null, "449.00", 10, "923",
						"Pernil assado para a ceia de Natal.", null, false, "pernil"),
				item("Banda de leitoa", CAT_CARNES, "UN", null, "499.00", 8, "634",
						"Banda de leitoa assada.", null, false, "banda-leitoa"),

				// —— Acompanhamentos ——
				item("Arroz à grega", CAT_ACOMP, "KG", null, "69.99", 40, "631",
						"Arroz à grega tradicional da casa.", null, false, "arroz-grega"),
				item("Arroz com bacalhau", CAT_ACOMP, "KG", null, "99.00", 30, "632",
						"Arroz cremoso com bacalhau.", null, false, "arroz-bacalhau"),
				item("Salpicão de frango", CAT_ACOMP, "KG", null, "84.99", 35, "642",
						"Salpicão de frango cremoso.", null, false, "salpicao"),
				item("Farofa", CAT_ACOMP, "KG", null, "69.99", 40, "641",
						"Farofa da casa.", null, false, "farofa"),

				// —— Doces ——
				item("Pavê", CAT_DOCES, "KG", null, "79.90", 25, "560",
						"Biscoito champanhe, chocolate, creme quatro leite e gotas de chocolate.", null, false, "pave"),
				item("Rabanada tradicional", CAT_DOCES, "KG", null, "59.90", 30, "64",
						"Sobremesa tradicional natalina com leite condensado, canela e açúcar.", null, false,
						"rabanada-tradicional"),
				item("Rabanada assada", CAT_DOCES, "KG", null, "59.90", 30, "65",
						"Sobremesa tradicional natalina com leite condensado, canela e açúcar.", null, false,
						"rabanada-assada"),
				item("Taça de sobremesa", CAT_DOCES, "UN", "Moranguito ou Banoffee", "139.90", 20, "806",
						"Escolha o sabor: Moranguito ou Banoffee.", null, false, "taca-sobremesa"),
				item("Bolos natalinos", CAT_DOCES, "UN", "Casadinho", "129.00", 15, "925",
						"Casadinho (chocolate ao leite e chocolate branco) especialmente decorados, aprox. 1,5 kg.",
						null, false, "bolos-natalinos"),
				item("Mousse", CAT_DOCES, "KG", "Maracujá ou Limão", "79.90", 25, "924",
						"Escolha o sabor: Maracujá ou Limão.", null, false, "mousse"),
				item("Pudim de leite condensado (P)", CAT_DOCES, "P", null, "55.00", 20, "255",
						"Leite condensado, leite e ovos. Tamanho pequeno.", null, false, "pudim-p"),
				item("Pudim de leite condensado (G)", CAT_DOCES, "G", null, "85.00", 18, "254",
						"Leite condensado, leite e ovos. Tamanho grande.", null, false, "pudim-g"),

				// —— Salgados / outros ——
				item("Pão para rabanada", CAT_SALGADOS, "UN", null, "9.99", 50, "596",
						"Pão tipo bisnaga com aproximadamente 60 cm, para o preparo de rabanadas.", null, false,
						"pao-rabanada"),
				item("Torta de camarão", CAT_SALGADOS, "KG", null, "159.90", 20, "171",
						"Camarão, creme de leite, leite de coco e temperos especiais. Opções: aprox. 1 kg ou 2 kg.",
						null, false, "torta-camarao"),
				item("Torta de bacalhau", CAT_SALGADOS, "KG", null, "149.90", 20, "574",
						"Bacalhau, batata, creme de leite e temperos especiais. Opções: aprox. 1 kg ou 2 kg.",
						null, false, "torta-bacalhau"),

				// —— Kits ——
				item("Kit 01 — aproximadamente 10 pessoas", CAT_KITS, "KIT", "Chester ou Fiesta", "649.00", 10, "926",
						"• 1 Ave Chester ou Fiesta\n• 1 kg Arroz à grega\n• 1 kg Rabanada\n• 1 kg Farofa\n• 1 Pudim pequeno",
						10, true, "kit-01"),
				item("Kit 02 — aproximadamente 20 pessoas", CAT_KITS, "KIT", "Chester ou Fiesta", "1099.00", 8, "927",
						"• 1 Ave Chester ou Fiesta\n• 1 Lombo\n• 2 kg Farofa\n• 3 kg Arroz à grega\n• 1 kg Mousse\n• 1 Pudim grande\n• 1 kg Rabanada",
						20, true, "kit-02"));
	}

	private static SeedItem item(String descricao, String categoria, String tamanho, String sabor, String preco,
			Integer estoque, String codigo, String detalhes, Integer servePessoas, boolean kit, String imagePrefix) {
		return new SeedItem(descricao, categoria, tamanho, sabor, new BigDecimal(preco), estoque, codigo, detalhes,
				servePessoas, kit, imagePrefix);
	}
}
