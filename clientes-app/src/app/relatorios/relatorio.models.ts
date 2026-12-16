export interface RelatorioKpis {
  clientesUnicos?: number;
  pedidos?: number;
  faturamento?: number;
  ticketMedio?: number;
  produtosDistintos?: number;
  unidadesVendidas?: number;
}

export interface RelatorioSerieTemporal {
  periodo: string;
  pedidos: number;
  faturamento: number;
}

export interface RelatorioClienteCompra {
  clienteId: number;
  clienteNome: string;
  clienteCpf: string;
  qtdPedidos: number;
  totalGasto: number;
  primeiraCompra: string;
  ultimaCompra: string;
}

export interface RelatorioProdutoVendido {
  produtoId: number;
  produtoDescricao: string;
  categoria: string;
  unidadesVendidas: number;
  faturamentoBruto: number;
  qtdPedidos: number;
}

export interface RelatorioClientesResponse {
  inicio: string;
  fim: string;
  kpis: RelatorioKpis;
  serieTemporal: RelatorioSerieTemporal[];
  itens: RelatorioClienteCompra[];
}

export interface RelatorioProdutosResponse {
  inicio: string;
  fim: string;
  kpis: RelatorioKpis;
  serieTemporal: RelatorioSerieTemporal[];
  itens: RelatorioProdutoVendido[];
}
