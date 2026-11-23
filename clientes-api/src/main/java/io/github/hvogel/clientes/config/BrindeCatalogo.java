package io.github.hvogel.clientes.config;

import java.util.List;

public final class BrindeCatalogo {

	private BrindeCatalogo() {
	}

	public record SeedItem(String nome, String descricao, int estoque, String imagePrefix) {
	}

	public static List<SeedItem> catalogoBase() {
		return List.of(
				new SeedItem("Caneca Clientes Mais+",
						"Caneca de porcelana com logo da padaria — brinde de fidelidade.", 80, "caneca-padaria"),
				new SeedItem("Sacola kraft personalizada",
						"Sacola ecológica kraft com carimbo da padaria.", 120, "sacola-kraft"),
				new SeedItem("Chaveiro croissant",
						"Mini chaveiro em formato de croissant dourado.", 100, "chaveiro-croissant"),
				new SeedItem("Ímã pão francês",
						"Ímã de geladeira em formato de pão francês.", 90, "ima-pao"),
				new SeedItem("Avental infantil",
						"Avental kids para pequenos confeiteiros.", 40, "avental-kids"),
				new SeedItem("Kit forminhas cupcake",
						"Conjunto de forminhas coloridas para cupcakes.", 70, "forminhas-cupcake"),
				new SeedItem("Mini caderno de receitas",
						"Caderninho com receitas clássicas da casa.", 60, "caderno-receitas"),
				new SeedItem("Espátula de silicone",
						"Espátula pequena para cozinha — com tag da padaria.", 50, "espatula-silicone"));
	}
}
