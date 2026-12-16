import { Component, OnInit } from '@angular/core';
import { ChartDataSets, ChartOptions, ChartType } from 'chart.js';
import { Color, Label } from 'ng2-charts';
import { RelatorioService } from '../relatorio.service';
import {
  RelatorioClienteCompra,
  RelatorioClientesResponse,
  RelatorioProdutoVendido,
  RelatorioProdutosResponse,
  RelatorioSerieTemporal
} from './relatorio.models';

type AbaRelatorio = 'clientes' | 'produtos';
type SortDir = 'asc' | 'desc';

@Component({
  selector: 'app-relatorios',
  templateUrl: './relatorios.component.html',
  styleUrls: ['./relatorios.component.css']
})
export class RelatoriosComponent implements OnInit {

  aba: AbaRelatorio = 'clientes';
  inicio = '';
  fim = '';
  loading = false;
  erro = '';

  clientesResp: RelatorioClientesResponse = null;
  produtosResp: RelatorioProdutosResponse = null;

  clientesSortField: keyof RelatorioClienteCompra = 'totalGasto';
  clientesSortDir: SortDir = 'desc';
  produtosSortField: keyof RelatorioProdutoVendido = 'unidadesVendidas';
  produtosSortDir: SortDir = 'desc';

  pageClientes = 1;
  pageProdutos = 1;
  pageSize = 8;

  // Charts — série temporal
  lineChartType: ChartType = 'line';
  lineChartLegend = true;
  lineChartData: ChartDataSets[] = [];
  lineChartLabels: Label[] = [];
  lineChartOptions: ChartOptions = {
    responsive: true,
    maintainAspectRatio: false,
    legend: { position: 'bottom', labels: { boxWidth: 12, fontSize: 11 } },
    scales: {
      xAxes: [{ gridLines: { display: false }, ticks: { fontSize: 10, maxRotation: 0 } }],
      yAxes: [{
        ticks: { beginAtZero: true, fontSize: 10 },
        gridLines: { color: 'rgba(148,163,184,0.25)' }
      }]
    }
  };
  lineChartColors: Color[] = [
    {
      backgroundColor: 'rgba(37,99,235,0.12)',
      borderColor: '#2563eb',
      pointBackgroundColor: '#1d4ed8',
      pointBorderColor: '#fff',
      borderWidth: 2
    },
    {
      backgroundColor: 'rgba(5,150,105,0.10)',
      borderColor: '#059669',
      pointBackgroundColor: '#047857',
      pointBorderColor: '#fff',
      borderWidth: 2
    }
  ];

  // Charts — ranking
  barChartType: ChartType = 'horizontalBar';
  barChartLegend = false;
  barChartData: ChartDataSets[] = [];
  barChartLabels: Label[] = [];
  barChartOptions: ChartOptions = {
    responsive: true,
    maintainAspectRatio: false,
    legend: { display: false },
    scales: {
      xAxes: [{ ticks: { beginAtZero: true, fontSize: 10 }, gridLines: { color: 'rgba(148,163,184,0.2)' } }],
      yAxes: [{ ticks: { fontSize: 11 }, gridLines: { display: false } }]
    }
  };
  barChartColors: Color[] = [
    {
      backgroundColor: [
        'rgba(37,99,235,0.85)',
        'rgba(14,165,233,0.85)',
        'rgba(5,150,105,0.85)',
        'rgba(217,119,6,0.85)',
        'rgba(124,58,237,0.85)',
        'rgba(225,29,72,0.80)',
        'rgba(15,118,110,0.85)',
        'rgba(67,56,202,0.85)'
      ],
      borderWidth: 0
    }
  ];

  constructor(private relatorioService: RelatorioService) { }

  ngOnInit(): void {
    this.aplicarPreset('30');
    this.carregar();
  }

  get clientesOrdenados(): RelatorioClienteCompra[] {
    const itens = [...(this.clientesResp?.itens || [])];
    const field = this.clientesSortField;
    const dir = this.clientesSortDir === 'asc' ? 1 : -1;
    return itens.sort((a, b) => this.cmp(a[field], b[field]) * dir);
  }

  get produtosOrdenados(): RelatorioProdutoVendido[] {
    const itens = [...(this.produtosResp?.itens || [])];
    const field = this.produtosSortField;
    const dir = this.produtosSortDir === 'asc' ? 1 : -1;
    return itens.sort((a, b) => this.cmp(a[field], b[field]) * dir);
  }

  selecionarAba(aba: AbaRelatorio): void {
    if (this.aba === aba) {
      return;
    }
    this.aba = aba;
    this.carregar();
  }

  aplicarPreset(dias: string): void {
    const hoje = new Date();
    const fim = this.toIsoDate(hoje);
    let ini: Date;
    if (dias === 'mes') {
      ini = new Date(hoje.getFullYear(), hoje.getMonth(), 1);
    } else if (dias === 'ano') {
      ini = new Date(hoje.getFullYear(), 0, 1);
    } else {
      const n = Number(dias) || 30;
      ini = new Date(hoje);
      ini.setDate(ini.getDate() - (n - 1));
    }
    this.inicio = this.toIsoDate(ini);
    this.fim = fim;
  }

  carregar(): void {
    if (!this.inicio || !this.fim) {
      this.erro = 'Informe o período inicial e final.';
      return;
    }
    this.loading = true;
    this.erro = '';
    if (this.aba === 'clientes') {
      this.pageClientes = 1;
      this.relatorioService.clientesCompras(this.inicio, this.fim).subscribe({
        next: (res) => {
          this.clientesResp = res;
          this.montarChartsClientes(res);
          this.loading = false;
        },
        error: (err) => {
          this.loading = false;
          this.erro = err?.error?.message || 'Não foi possível carregar o relatório de clientes.';
        }
      });
    } else {
      this.pageProdutos = 1;
      this.relatorioService.produtosVendidos(this.inicio, this.fim).subscribe({
        next: (res) => {
          this.produtosResp = res;
          this.montarChartsProdutos(res);
          this.loading = false;
        },
        error: (err) => {
          this.loading = false;
          this.erro = err?.error?.message || 'Não foi possível carregar o relatório de produtos.';
        }
      });
    }
  }

  sortClientes(field: keyof RelatorioClienteCompra): void {
    if (this.clientesSortField === field) {
      this.clientesSortDir = this.clientesSortDir === 'asc' ? 'desc' : 'asc';
    } else {
      this.clientesSortField = field;
      this.clientesSortDir = field === 'clienteNome' || field === 'clienteCpf' ? 'asc' : 'desc';
    }
    this.pageClientes = 1;
  }

  sortProdutos(field: keyof RelatorioProdutoVendido): void {
    if (this.produtosSortField === field) {
      this.produtosSortDir = this.produtosSortDir === 'asc' ? 'desc' : 'asc';
    } else {
      this.produtosSortField = field;
      this.produtosSortDir = field === 'produtoDescricao' || field === 'categoria' ? 'asc' : 'desc';
    }
    this.pageProdutos = 1;
  }

  arrowClientes(field: keyof RelatorioClienteCompra): string {
    if (this.clientesSortField !== field) {
      return '';
    }
    return this.clientesSortDir === 'asc' ? '▲' : '▼';
  }

  arrowProdutos(field: keyof RelatorioProdutoVendido): string {
    if (this.produtosSortField !== field) {
      return '';
    }
    return this.produtosSortDir === 'asc' ? '▲' : '▼';
  }

  exportarCsv(): void {
    if (this.aba === 'clientes') {
      this.exportClientesCsv();
    } else {
      this.exportProdutosCsv();
    }
  }

  formatPreco(v: number): string {
    return (Number(v) || 0).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
  }

  formatData(iso: string): string {
    if (!iso) {
      return '—';
    }
    const d = new Date(iso);
    if (Number.isNaN(d.getTime())) {
      return iso;
    }
    return d.toLocaleString('pt-BR', {
      day: '2-digit', month: '2-digit', year: 'numeric',
      hour: '2-digit', minute: '2-digit'
    });
  }

  formatCpf(cpf: string): string {
    const d = (cpf || '').replace(/\D/g, '');
    if (d.length !== 11) {
      return cpf || '—';
    }
    return d.replace(/(\d{3})(\d{3})(\d{3})(\d{2})/, '$1.$2.$3-$4');
  }

  private montarChartsClientes(res: RelatorioClientesResponse): void {
    this.aplicarSerie(res?.serieTemporal || []);
    const top = [...(res?.itens || [])].slice(0, 8);
    this.barChartLabels = top.map(i => this.corta(i.clienteNome || `#${i.clienteId}`, 18));
    this.barChartData = [{
      data: top.map(i => Number(i.totalGasto) || 0),
      label: 'Total gasto (R$)'
    }];
    this.barChartColors = [{
      backgroundColor: this.palette(top.length),
      borderWidth: 0
    }];
  }

  private montarChartsProdutos(res: RelatorioProdutosResponse): void {
    this.aplicarSerie(res?.serieTemporal || []);
    const top = [...(res?.itens || [])].slice(0, 8);
    this.barChartLabels = top.map(i => this.corta(i.produtoDescricao || `#${i.produtoId}`, 20));
    this.barChartData = [{
      data: top.map(i => Number(i.unidadesVendidas) || 0),
      label: 'Unidades'
    }];
    this.barChartColors = [{
      backgroundColor: this.palette(top.length),
      borderWidth: 0
    }];
  }

  private aplicarSerie(serie: RelatorioSerieTemporal[]): void {
    this.lineChartLabels = serie.map(s => this.labelPeriodo(s.periodo));
    this.lineChartData = [
      { data: serie.map(s => Number(s.faturamento) || 0), label: 'Faturamento (R$)', fill: true },
      { data: serie.map(s => Number(s.pedidos) || 0), label: 'Pedidos', fill: false, yAxisID: undefined }
    ];
  }

  private exportClientesCsv(): void {
    const rows = this.clientesOrdenados;
    const header = ['Cliente ID', 'Nome', 'CPF', 'Qtd Pedidos', 'Total Gasto', 'Primeira Compra', 'Última Compra'];
    const lines = rows.map(r => [
      r.clienteId,
      this.csvSafe(r.clienteNome),
      this.csvSafe(r.clienteCpf),
      r.qtdPedidos,
      (Number(r.totalGasto) || 0).toFixed(2).replace('.', ','),
      this.csvSafe(r.primeiraCompra),
      this.csvSafe(r.ultimaCompra)
    ].join(';'));
    this.downloadCsv(`clientes-compras_${this.inicio}_${this.fim}.csv`, [header.join(';'), ...lines]);
  }

  private exportProdutosCsv(): void {
    const rows = this.produtosOrdenados;
    const header = ['Produto ID', 'Descrição', 'Categoria', 'Unidades', 'Faturamento Bruto', 'Qtd Pedidos'];
    const lines = rows.map(r => [
      r.produtoId,
      this.csvSafe(r.produtoDescricao),
      this.csvSafe(r.categoria || 'Outros'),
      r.unidadesVendidas,
      (Number(r.faturamentoBruto) || 0).toFixed(2).replace('.', ','),
      r.qtdPedidos
    ].join(';'));
    this.downloadCsv(`produtos-vendidos_${this.inicio}_${this.fim}.csv`, [header.join(';'), ...lines]);
  }

  private downloadCsv(filename: string, lines: string[]): void {
    const blob = new Blob(['\ufeff' + lines.join('\n')], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = filename;
    a.click();
    URL.revokeObjectURL(url);
  }

  private csvSafe(v: any): string {
    const s = String(v ?? '');
    if (s.includes(';') || s.includes('"') || s.includes('\n')) {
      return `"${s.replace(/"/g, '""')}"`;
    }
    return s;
  }

  private cmp(a: any, b: any): number {
    if (a == null && b == null) { return 0; }
    if (a == null) { return -1; }
    if (b == null) { return 1; }
    if (typeof a === 'number' && typeof b === 'number') {
      return a - b;
    }
    return String(a).localeCompare(String(b), 'pt-BR', { numeric: true, sensitivity: 'base' });
  }

  private toIsoDate(d: Date): string {
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${y}-${m}-${day}`;
  }

  private labelPeriodo(p: string): string {
    if (!p) { return ''; }
    if (/^\d{4}-\d{2}-\d{2}$/.test(p)) {
      const [, m, d] = p.split('-');
      return `${d}/${m}`;
    }
    if (/^\d{4}-\d{2}$/.test(p)) {
      const [y, m] = p.split('-');
      return `${m}/${y}`;
    }
    return p;
  }

  private corta(s: string, n: number): string {
    if (!s) { return ''; }
    return s.length > n ? s.slice(0, n - 1) + '…' : s;
  }

  private palette(n: number): string[] {
    const base = [
      'rgba(37,99,235,0.85)', 'rgba(14,165,233,0.85)', 'rgba(5,150,105,0.85)',
      'rgba(217,119,6,0.85)', 'rgba(124,58,237,0.85)', 'rgba(225,29,72,0.80)',
      'rgba(15,118,110,0.85)', 'rgba(67,56,202,0.85)'
    ];
    return Array.from({ length: n }, (_, i) => base[i % base.length]);
  }
}
