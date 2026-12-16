package io.github.hvogel.clientes.config;

import java.util.List;

/**
 * Clientes fictícios de Brasília/DF com CEPs conferidos no ViaCEP.
 * Fotos ficam a cargo do {@link ClienteFotoSeedRunner}.
 */
public final class ClienteBrasiliaCatalogo {

	private ClienteBrasiliaCatalogo() {
	}

	public record SeedItem(
			String nome,
			String cpf,
			String cep,
			String endereco,
			String complemento,
			String cidade,
			String uf,
			String pix) {
	}

	public static List<SeedItem> catalogoBase() {
		return List.of(
				new SeedItem(
						"Ana Beatriz Nogueira",
						"39053344705",
						"70355090",
						"SQS 308 Bloco I - Asa Sul",
						"Apto 202",
						"Brasília",
						"DF",
						"ana.beatriz.nogueira@email.com"),
				new SeedItem(
						"Carlos Eduardo Lima",
						"52998224725",
						"70867100",
						"SQN 412 Bloco J - Asa Norte",
						"Apto 501",
						"Brasília",
						"DF",
						"61999887766"),
				new SeedItem(
						"Fernanda Ribeiro Santos",
						"15350946056",
						"71936500",
						"Rua Manacá - Sul (Águas Claras)",
						"Bloco 01 Apto 804",
						"Brasília",
						"DF",
						"fernanda.ribeiro@email.com"),
				new SeedItem(
						"João Pedro Almeida",
						"11144477735",
						"71625250",
						"SHIS QI 11 Conjunto 5 - Lago Sul",
						"Casa 12",
						"Brasília",
						"DF",
						"61988776655"),
				new SeedItem(
						"Mariana Costa Oliveira",
						"84756291058",
						"71025900",
						"QE 23 Área Especial 1 - Guará II",
						"Apto 103",
						"Brasília",
						"DF",
						"mariana.costa@email.com"),
				new SeedItem(
						"Rafael Souza Mendes",
						"26384915006",
						"71010050",
						"QI 2 Bloco E - Guará I",
						"Apto 304",
						"Brasília",
						"DF",
						"61997654321"),
				new SeedItem(
						"Patricia Helena Duarte",
						"65841237071",
						"72010900",
						"Praça do Relógio Lote A - Taguatinga Centro",
						"Sala comercial 2",
						"Brasília",
						"DF",
						"patricia.duarte@email.com"),
				new SeedItem(
						"Lucas Gabriel Ferreira",
						"97412563025",
						"72220100",
						"QNN 10 - Ceilândia Sul",
						"Casa 45",
						"Brasília",
						"DF",
						"61996543210"),
				new SeedItem(
						"Camila Rodrigues Araujo",
						"41257896067",
						"70680350",
						"CCSW 3 - Setor Sudoeste",
						"Apto 1201",
						"Brasília",
						"DF",
						"camila.araujo@email.com"),
				new SeedItem(
						"Bruno Henrique Carvalho",
						"78563214071",
						"70390130",
						"SGAS 913 - Asa Sul",
						"Loja 15",
						"Brasília",
						"DF",
						"61995432109"),
				new SeedItem(
						"Larissa Martins Correia",
						"36985214746",
						"71900100",
						"Avenida das Castanheiras - Norte (Águas Claras)",
						"Apto 602",
						"Brasília",
						"DF",
						"larissa.martins@email.com"),
				new SeedItem(
						"Diego Augusto Barbosa",
						"25874136991",
						"70734500",
						"CLN 105 - Asa Norte",
						"Apto 108",
						"Brasília",
						"DF",
						"61994321098"),
				new SeedItem(
						"Juliana Prestes Vieira",
						"14725836982",
						"71515010",
						"SHIN QI 7 Conjunto 1 - Lago Norte",
						"Casa 08",
						"Brasília",
						"DF",
						"juliana.vieira@email.com"),
				new SeedItem(
						"Thiago Moreira Pinto",
						"96385274128",
						"73015132",
						"Quadra 2 Conjunto A-6 Bloco 1 - Sobradinho",
						"Apto 922",
						"Brasília",
						"DF",
						"61993210987"),
				new SeedItem(
						"Amanda Cristina Rocha",
						"85274196373",
						"72405110",
						"Quadra 11 - Setor Central (Gama)",
						"Casa 27",
						"Brasília",
						"DF",
						"amanda.rocha@email.com")
		);
	}
}
