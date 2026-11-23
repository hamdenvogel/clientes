package io.github.hvogel.clientes.config;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Catálogo estático da padaria: base (seed inicial) + lançamentos (enriquecimento).
 */
public final class PadariaCatalogo {

	private PadariaCatalogo() {
	}

	public record SeedItem(String descricao, String categoria, String tamanho, String sabor, BigDecimal preco,
			Integer estoque, String imagePrefix, boolean lancamento) {
	}

	public static List<SeedItem> catalogoBase() {
		return List.of(
				item("Pão de queijo", "Pães", "PCT", "Queijo", "18.90", 80, "pao-de-queijo", false),
				item("Pão francês", "Pães", "UN", "Tradicional", "0.85", 250, "pao-frances", false),
				item("Pão de forma", "Pães", "PCT", "Tradicional", "9.50", 40, "pao-de-forma", false),
				item("Pão integral", "Pães", "UN", "Integral", "12.90", 35, "pao-integral", false),
				item("Pão doce", "Pães", "UN", "Doce", "4.50", 60, "pao-doce", false),
				item("Broa de milho", "Pães", "UN", "Milho", "6.90", 45, "broa-milho", false),
				item("Coxinha de frango", "Salgados", "UN", "Frango", "7.50", 120, "coxinha", false),
				item("Enroladinho de queijo", "Salgados", "UN", "Queijo", "6.50", 90, "enroladinho-queijo", false),
				item("Enroladinho de queijo e presunto", "Salgados", "UN", "Queijo e Presunto", "7.00", 90,
						"enroladinho-presunto", false),
				item("Empada de frango", "Salgados", "UN", "Frango", "8.00", 70, "empada-frango", false),
				item("Pastel de queijo", "Salgados", "UN", "Queijo", "9.00", 55, "pastel-queijo", false),
				item("Quiche de legumes", "Salgados", "FATIA", "Legumes", "11.90", 30, "quiche-legumes", false),
				item("Croissant", "Folhados", "UN", "Manteiga", "10.50", 40, "croissant", false),
				item("Bolo de chocolate", "Bolos", "FATIA", "Chocolate", "12.00", 25, "bolo-chocolate", false),
				item("Bolo de cenoura", "Bolos", "FATIA", "Cenoura", "10.00", 25, "bolo-cenoura", false),
				item("Sonho de creme", "Doces", "UN", "Creme", "8.50", 40, "sonho-creme", false),
				item("Brigadeiro gourmet", "Doces", "UN", "Chocolate", "5.00", 100, "brigadeiro", false),
				item("Café expresso", "Bebidas", "UN", "Café", "6.00", 200, "cafe-expresso", false));
	}

	public static List<SeedItem> catalogoLancamentos() {
		return List.of(
				item("Bem casado", "Doces", "UN", "Doce de leite", "4.50", 80, "bem-casado", true),
				item("Torta de frango", "Salgados", "FATIA", "Frango", "14.90", 28, "torta-frango", true),
				item("Pizza calabresa", "Pizzas", "FATIA", "Calabresa", "12.50", 40, "pizza-calabresa", true),
				item("Pão de batata", "Pães", "UN", "Batata", "5.90", 50, "pao-batata", true),
				item("Esfirra de carne", "Salgados", "UN", "Carne", "7.90", 70, "esfirra-carne", true),
				item("Risole de camarão", "Salgados", "UN", "Camarão", "9.50", 45, "risole-camarao", true),
				item("Bolo de fubá", "Bolos", "FATIA", "Fubá", "9.00", 30, "bolo-fuba", true),
				item("Pudim de leite", "Doces", "FATIA", "Leite condensado", "8.90", 35, "pudim-leite", true),
				item("Cappuccino", "Bebidas", "UN", "Café com leite", "9.50", 120, "cappuccino", true),
				item("Sanduíche natural", "Lanches", "UN", "Peito de peru", "13.90", 25, "sanduiche-natural", true),
				item("Quibe", "Salgados", "UN", "Carne", "6.90", 60, "quibe", true),
				item("Folhado de frango", "Folhados", "UN", "Frango", "11.50", 35, "folhado-frango", true),
				item("Torta de limão", "Doces", "FATIA", "Limão", "11.00", 22, "torta-limao", true),
				item("Pão sírio", "Pães", "PCT", "Tradicional", "8.50", 40, "pao-sirio", true),
				item("Mini pizza mussarela", "Pizzas", "UN", "Mussarela", "10.90", 48, "mini-pizza-mussarela", true),
				item("Cookie de chocolate", "Doces", "UN", "Chocolate", "6.50", 90, "cookie-chocolate", true),
				item("Suco de laranja", "Bebidas", "UN", "Laranja", "8.00", 80, "suco-laranja", true),
				item("Empada de palmito", "Salgados", "UN", "Palmito", "8.50", 40, "empada-palmito", true),
				item("Chouquette", "Doces", "UN", "Baunilha", "5.50", 55, "chouquette", true),
				item("Focaccia", "Pães", "FATIA", "Alecrim", "14.00", 20, "focaccia", true),
				// 2º lote de lançamentos
				item("Croissant de chocolate", "Folhados", "UN", "Chocolate", "12.90", 40, "croissant-chocolate", true),
				item("Croissant de amêndoas", "Folhados", "UN", "Amêndoas", "13.50", 35, "croissant-amendoas", true),
				item("Pain au chocolat", "Folhados", "UN", "Chocolate", "11.90", 40, "pain-au-chocolat", true),
				item("Pão na chapa com manteiga", "Pães", "UN", "Manteiga", "4.90", 80, "pao-na-chapa", true),
				item("Baguete tradicional", "Pães", "UN", "Tradicional", "9.90", 30, "baguete", true),
				item("Pão australiano", "Pães", "UN", "Mel", "11.50", 25, "pao-australiano", true),
				item("Coxinha de costela", "Salgados", "UN", "Costela", "9.90", 55, "coxinha-costela", true),
				item("Bolinho de bacalhau", "Salgados", "UN", "Bacalhau", "10.50", 45, "bolinho-bacalhau", true),
				item("Pastel de carne", "Salgados", "UN", "Carne", "9.50", 60, "pastel-carne", true),
				item("Empada de camarão", "Salgados", "UN", "Camarão", "11.00", 35, "empada-camarao", true),
				item("Bolo red velvet", "Bolos", "FATIA", "Cream cheese", "14.90", 20, "bolo-red-velvet", true),
				item("Bolo de coco", "Bolos", "FATIA", "Coco", "10.50", 25, "bolo-coco", true),
				item("Cheesecake de frutas vermelhas", "Doces", "FATIA", "Frutas vermelhas", "16.90", 18, "cheesecake", true),
				item("Brownie com nozes", "Doces", "UN", "Chocolate", "8.90", 50, "brownie", true),
				item("Donut glacê", "Doces", "UN", "Baunilha", "7.50", 40, "donut", true),
				item("Churros recheado", "Doces", "UN", "Doce de leite", "8.00", 45, "churros", true),
				item("Açaí na tigela", "Doces", "UN", "Açaí", "18.90", 30, "acai", true),
				item("Chocolate quente", "Bebidas", "UN", "Chocolate", "9.90", 70, "chocolate-quente", true),
				item("Chá gelado de limão", "Bebidas", "UN", "Limão", "7.50", 60, "cha-gelado", true),
				item("Wrap de frango", "Lanches", "UN", "Frango", "15.90", 22, "wrap-frango", true),
				// 3º lote de lançamentos
				item("Mousse de maracujá", "Doces", "UN", "Maracujá", "9.90", 35, "mousse-maracuja", true),
				item("Torta holandesa", "Doces", "FATIA", "Chocolate", "14.50", 20, "torta-holandesa", true),
				item("Éclair de chocolate", "Doces", "UN", "Chocolate", "8.90", 40, "eclair-chocolate", true),
				item("Canelé", "Doces", "UN", "Baunilha", "7.50", 45, "canele", true),
				item("Beijinho gourmet", "Doces", "UN", "Coco", "4.50", 100, "beijinho", true),
				item("Pão de alho", "Pães", "UN", "Alho", "6.90", 50, "pao-alho", true),
				item("Ciabatta", "Pães", "UN", "Tradicional", "10.90", 28, "ciabatta", true),
				item("Quiche lorraine", "Salgados", "FATIA", "Bacon", "13.90", 24, "quiche-lorraine", true),
				item("Pastel de pizza", "Salgados", "UN", "Mussarela", "9.90", 55, "pastel-pizza", true),
				item("Hot dog gourmet", "Lanches", "UN", "Salsicha", "14.90", 30, "hot-dog-gourmet", true),
				item("Milkshake de chocolate", "Bebidas", "UN", "Chocolate", "16.90", 40, "milkshake-chocolate", true),
				item("Smoothie de morango", "Bebidas", "UN", "Morango", "14.50", 35, "smoothie-morango", true),
				item("Café com leite", "Bebidas", "UN", "Café", "7.50", 150, "cafe-com-leite", true),
				item("Panqueca americana", "Lanches", "UN", "Maple", "12.90", 25, "panqueca", true),
				item("Rocambole de doce de leite", "Doces", "FATIA", "Doce de leite", "11.90", 22, "rocambole-doce-leite", true),
				item("Pão de hambúrguer", "Pães", "PCT", "Tradicional", "8.90", 40, "pao-hamburguer", true),
				item("Torrada com abacate", "Lanches", "UN", "Abacate", "15.50", 18, "torrada-abacate", true),
				item("Bombom de uva", "Doces", "UN", "Uva", "5.50", 80, "bombom-uva", true),
				// 4º lote de lançamentos
				item("Pavê de chocolate", "Doces", "FATIA", "Chocolate", "12.90", 22, "pave-chocolate", true),
				item("Torta de banana", "Doces", "FATIA", "Banana", "11.50", 20, "torta-banana", true),
				item("Macaron sortido", "Doces", "UN", "Sortido", "6.90", 60, "macaron", true),
				item("Palmier", "Folhados", "UN", "Açúcar", "5.50", 45, "palmier", true),
				item("Pretzel", "Pães", "UN", "Salgado", "8.90", 30, "pretzel", true),
				item("Pão de centeio", "Pães", "UN", "Centeio", "13.90", 25, "pao-centeio", true),
				item("Esfirra de queijo", "Salgados", "UN", "Queijo", "7.50", 65, "esfirra-queijo", true),
				item("Pastel de palmito", "Salgados", "UN", "Palmito", "9.90", 40, "pastel-palmito", true),
				item("Salgado assado misto", "Salgados", "UN", "Misto", "8.50", 50, "salgado-assado", true),
				item("Waffle belga", "Doces", "UN", "Maple", "14.90", 28, "waffle", true),
				item("Crepe doce", "Doces", "UN", "Nutella", "13.50", 24, "crepe-doce", true),
				item("Vitamina de banana", "Bebidas", "UN", "Banana", "11.90", 35, "vitamina-banana", true),
				item("Água de coco", "Bebidas", "UN", "Coco", "8.00", 50, "agua-coco", true),
				item("Pizza marguerita", "Pizzas", "FATIA", "Mussarela", "12.90", 35, "pizza-marguerita", true),
				item("Bolo no pote", "Doces", "UN", "Chocolate", "9.90", 40, "bolo-pote", false));
	}

	/** Descrições que realmente entram como novidade no cardápio. */
	private static final java.util.Set<String> NOVIDADES = java.util.Set.of(
			"Bem casado",
			"Torta de frango",
			"Pizza calabresa",
			"Croissant de chocolate",
			"Açaí na tigela");

	public static List<SeedItem> catalogoCompleto() {
		List<SeedItem> todos = new ArrayList<>();
		todos.addAll(catalogoBase());
		todos.addAll(catalogoLancamentos());
		return List.copyOf(todos);
	}

	private static SeedItem item(String descricao, String categoria, String tamanho, String sabor, String preco,
			Integer estoque, String imagePrefix, boolean lancamentoIgnorado) {
		// "lançamento" no catálogo de enriquecimento ≠ novidade do cardápio.
		// Só a whitelist NOVIDADES recebe o badge.
		boolean novidade = NOVIDADES.contains(descricao);
		return new SeedItem(descricao, categoria, tamanho, sabor, new BigDecimal(preco), estoque, imagePrefix,
				novidade);
	}
}
