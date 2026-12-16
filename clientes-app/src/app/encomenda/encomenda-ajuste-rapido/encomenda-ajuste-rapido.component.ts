import {
  Component, EventEmitter, HostListener, Input, OnChanges,
  Output, SimpleChanges
} from '@angular/core';
import { Router } from '@angular/router';
import { Alert } from 'src/app/alert';
import { Constants } from 'src/app/shared/constants';
import { Brinde } from '../../brinde/brinde';
import { BrindeService } from '../../brinde.service';
import { Produto } from '../../produto/produto';
import { disponivelParaOferta } from '../../produto/status-produto';
import { ProdutoService } from '../../produto.service';
import { EncomendaService } from '../../encomenda.service';
import {
  Encomenda, EncomendaBrinde, ItemEncomenda, TipoDesconto
} from '../encomenda';

@Component({
  selector: 'app-encomenda-ajuste-rapido',
  templateUrl: './encomenda-ajuste-rapido.component.html',
  styleUrls: ['./encomenda-ajuste-rapido.component.css']
})
export class EncomendaAjusteRapidoComponent implements OnChanges {

  @Input() encomendaId: number;
  @Output() salvo = new EventEmitter<Encomenda>();
  @Output() fechado = new EventEmitter<void>();

  encomenda: Encomenda = new Encomenda();
  produtos: Produto[] = [];
  brindes: Brinde[] = [];
  listAlerts: Alert[] = [];
  readonly TimeOut = Constants.TIMEOUT;

  carregando = false;
  salvando = false;
  carregandoCatalogos = false;
  bloqueado = false;
  motivoBloqueio = '';

  aba: 'itens' | 'brindes' = 'itens';
  filtroProduto = '';
  filtroBrinde = '';
  produtoSelecionadoId: number = null;
  brindeSelecionadoId: number = null;
  qtdNova = 1;
  qtdBrindeNova = 1;
  seletorProdutoAberto = false;
  seletorBrindeAberto = false;

  constructor(
    private service: EncomendaService,
    private produtoService: ProdutoService,
    private brindeService: BrindeService,
    private router: Router
  ) {}

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['encomendaId'] && this.encomendaId) {
      this.abrir(this.encomendaId);
    }
  }

  @HostListener('document:keydown.escape')
  onEscape(): void {
    if (this.seletorProdutoAberto) {
      this.seletorProdutoAberto = false;
      return;
    }
    if (this.seletorBrindeAberto) {
      this.seletorBrindeAberto = false;
      return;
    }
    if (!this.salvando) {
      this.cancelar();
    }
  }

  get produtosFiltrados(): Produto[] {
    const termo = (this.filtroProduto || '').trim().toLowerCase();
    let lista = this.produtos || [];
    if (termo) {
      lista = lista.filter(p =>
        `${p.descricao || ''} ${p.categoria || ''} ${p.sabor || ''}`.toLowerCase().includes(termo)
      );
    }
    return lista.slice().sort((a, b) => {
      const aOk = disponivelParaOferta(a.status, a.dataEstreia) ? 0 : 1;
      const bOk = disponivelParaOferta(b.status, b.dataEstreia) ? 0 : 1;
      return aOk - bOk || (a.descricao || '').localeCompare(b.descricao || '', 'pt-BR');
    });
  }

  get brindesFiltrados(): Brinde[] {
    const termo = (this.filtroBrinde || '').trim().toLowerCase();
    let lista = (this.brindes || []).filter(b => b.ativo !== false);
    if (termo) {
      lista = lista.filter(b =>
        `${b.nome || ''} ${b.descricao || ''}`.toLowerCase().includes(termo)
      );
    }
    return lista.slice().sort((a, b) => (a.nome || '').localeCompare(b.nome || '', 'pt-BR'));
  }

  get subtotalBruto(): number {
    return (this.encomenda.itens || []).reduce((acc, item) => acc + this.subtotalBrutoItem(item), 0);
  }

  get totalDescontoItens(): number {
    return (this.encomenda.itens || []).reduce((acc, item) => acc + this.descontoAbsolutoItem(item), 0);
  }

  get subtotalAposItens(): number {
    return Math.max(0, this.round2(this.subtotalBruto - this.totalDescontoItens));
  }

  get descontoCarrinhoAbsoluto(): number {
    return this.calcularDesconto(
      this.subtotalAposItens,
      Number(this.encomenda.descontoValor || 0),
      this.encomenda.descontoTipo || 'VALOR'
    );
  }

  get totalEconomia(): number {
    return this.round2(this.totalDescontoItens + this.descontoCarrinhoAbsoluto);
  }

  get totalCalculado(): number {
    return Math.max(0, this.round2(this.subtotalAposItens - this.descontoCarrinhoAbsoluto));
  }

  get totalItens(): number {
    return (this.encomenda.itens || []).reduce((acc, item) => acc + Number(item.quantidade || 0), 0);
  }

  get totalBrindes(): number {
    return (this.encomenda.brindes || []).reduce((acc, item) => acc + Number(item.quantidade || 0), 0);
  }

  abrir(id: number): void {
    this.listAlerts = [];
    this.bloqueado = false;
    this.motivoBloqueio = '';
    this.salvando = false;
    this.aba = 'itens';
    this.seletorProdutoAberto = false;
    this.seletorBrindeAberto = false;
    this.filtroProduto = '';
    this.filtroBrinde = '';
    this.produtoSelecionadoId = null;
    this.brindeSelecionadoId = null;
    this.qtdNova = 1;
    this.qtdBrindeNova = 1;
    this.carregando = true;
    this.carregarCatalogos();

    this.service.obterPorId(id).subscribe({
      next: (enc) => {
        this.encomenda = {
          ...enc,
          itens: (enc.itens || []).map(i => ({
            ...i,
            descontoValor: Number(i.descontoValor || 0),
            descontoTipo: i.descontoTipo === 'PERCENTUAL' ? 'PERCENTUAL' : 'VALOR'
          })),
          brindes: [...(enc.brindes || [])],
          descontoValor: Number(enc.descontoValor || 0),
          descontoTipo: enc.descontoTipo === 'PERCENTUAL' ? 'PERCENTUAL' : 'VALOR'
        };
        const status = enc?.status;
        if (status === 'FECHADA' || status === 'ENTREGUE' || status === 'CANCELADA') {
          this.bloqueado = true;
          this.motivoBloqueio = `Pedido ${status.toLowerCase()} — ajuste rápido indisponível.`;
        }
        this.carregando = false;
      },
      error: (err) => {
        this.carregando = false;
        this.pushAlert('danger', err?.error?.message || 'Não foi possível carregar o pedido.');
      }
    });
  }

  cancelar(): void {
    if (this.salvando) {
      return;
    }
    this.fechado.emit();
  }

  abrirFormularioCompleto(): void {
    if (!this.encomenda?.id) {
      return;
    }
    this.fechado.emit();
    this.router.navigate(['/encomenda/form', this.encomenda.id]);
  }

  salvar(): void {
    if (this.bloqueado || this.salvando || this.carregando) {
      return;
    }
    if (!this.encomenda.itens?.length) {
      this.pushAlert('danger', 'Inclua ao menos um item.');
      return;
    }
    if (!this.validarEstoqueBrindes()) {
      return;
    }

    this.salvando = true;
    const payload: Encomenda = {
      ...this.encomenda,
      descontoValor: Number(this.encomenda.descontoValor || 0),
      descontoTipo: this.encomenda.descontoTipo === 'PERCENTUAL' ? 'PERCENTUAL' : 'VALOR',
      itens: (this.encomenda.itens || []).map(i => ({
        ...i,
        descontoValor: Number(i.descontoValor || 0),
        descontoTipo: i.descontoTipo === 'PERCENTUAL' ? 'PERCENTUAL' : 'VALOR'
      })),
      brindes: this.encomenda.brindes || [],
      dataRetirada: this.encomenda.dataRetirada
        ? new Date(this.encomenda.dataRetirada).toISOString()
        : null
    };

    this.service.atualizar(payload).subscribe({
      next: (res) => {
        this.salvando = false;
        this.salvo.emit(res || payload);
      },
      error: (err) => {
        this.salvando = false;
        this.pushAlert('danger', err?.error?.message || 'Erro ao salvar ajuste.');
      }
    });
  }

  incluirProduto(produto: Produto, quantidade = 1): void {
    if (this.bloqueado || !produto?.id || quantidade < 1) {
      return;
    }
    if (!disponivelParaOferta(produto.status, produto.dataEstreia)) {
      this.pushAlert('danger', `"${produto.descricao}" não está disponível para oferta.`);
      return;
    }
    if (!this.encomenda.itens) {
      this.encomenda.itens = [];
    }
    const existente = this.encomenda.itens.find(i => +i.produtoId === +produto.id);
    if (existente) {
      existente.quantidade = Number(existente.quantidade) + Number(quantidade);
    } else {
      const item: ItemEncomenda = {
        produtoId: produto.id,
        produtoDescricao: produto.descricao,
        quantidade: Number(quantidade),
        precoUnitario: Number(produto.preco || 0),
        descontoValor: 0,
        descontoTipo: 'VALOR'
      };
      this.encomenda.itens = [...this.encomenda.itens, item];
    }
    this.seletorProdutoAberto = false;
    this.filtroProduto = '';
    this.aba = 'itens';
  }

  adicionarProdutoSelecionado(): void {
    if (!this.produtoSelecionadoId || this.qtdNova < 1) {
      this.pushAlert('danger', 'Selecione um produto e informe a quantidade.');
      return;
    }
    const produto = this.produtos.find(p => +p.id === +this.produtoSelecionadoId);
    if (!produto) {
      this.pushAlert('danger', 'Produto inválido.');
      return;
    }
    this.incluirProduto(produto, Number(this.qtdNova));
    this.produtoSelecionadoId = null;
    this.qtdNova = 1;
  }

  alterarQtdItem(index: number, delta: number): void {
    if (this.bloqueado) {
      return;
    }
    const item = this.encomenda.itens[index];
    if (!item) {
      return;
    }
    const nova = Number(item.quantidade || 0) + delta;
    if (nova < 1) {
      this.removerItem(index);
      return;
    }
    item.quantidade = nova;
  }

  removerItem(index: number): void {
    if (this.bloqueado) {
      return;
    }
    this.encomenda.itens = this.encomenda.itens.filter((_, i) => i !== index);
  }

  setDescontoTipoItem(item: ItemEncomenda, tipo: TipoDesconto): void {
    if (this.bloqueado || !item) {
      return;
    }
    item.descontoTipo = tipo;
    if (tipo === 'PERCENTUAL' && Number(item.descontoValor || 0) > 100) {
      item.descontoValor = 100;
    }
  }

  onDescontoItemChange(item: ItemEncomenda, raw: any): void {
    if (this.bloqueado || !item) {
      return;
    }
    let v = Number(raw);
    if (!Number.isFinite(v) || v < 0) {
      v = 0;
    }
    if ((item.descontoTipo || 'VALOR') === 'PERCENTUAL' && v > 100) {
      v = 100;
    }
    item.descontoValor = v;
  }

  setDescontoTipoCarrinho(tipo: TipoDesconto): void {
    if (this.bloqueado) {
      return;
    }
    this.encomenda.descontoTipo = tipo;
    if (tipo === 'PERCENTUAL' && Number(this.encomenda.descontoValor || 0) > 100) {
      this.encomenda.descontoValor = 100;
    }
  }

  onDescontoCarrinhoChange(raw: any): void {
    if (this.bloqueado) {
      return;
    }
    let v = Number(raw);
    if (!Number.isFinite(v) || v < 0) {
      v = 0;
    }
    if ((this.encomenda.descontoTipo || 'VALOR') === 'PERCENTUAL' && v > 100) {
      v = 100;
    }
    this.encomenda.descontoValor = v;
  }

  adicionarBrinde(brinde: Brinde, quantidade = 1): void {
    if (this.bloqueado || !brinde?.id || quantidade < 1) {
      return;
    }
    if ((brinde.estoque || 0) < 1 && !this.qtdBrindeNoCarrinho(+brinde.id)) {
      this.pushAlert('danger', `Sem estoque para "${brinde.nome}".`);
      return;
    }
    const atual = (this.encomenda.brindes || [])
      .filter(i => +i.brindeId === +brinde.id)
      .reduce((acc, i) => acc + Number(i.quantidade || 0), 0);
    const desejado = atual + Number(quantidade);
    const disponivel = Number(brinde.estoque || 0) + atual;
    if (desejado > disponivel) {
      this.pushAlert('danger',
        `Estoque insuficiente para "${brinde.nome}" (disponível: ${disponivel}).`);
      return;
    }
    if (!this.encomenda.brindes) {
      this.encomenda.brindes = [];
    }
    const existente = this.encomenda.brindes.find(i => +i.brindeId === +brinde.id);
    if (existente) {
      existente.quantidade = Number(existente.quantidade) + Number(quantidade);
    } else {
      const item: EncomendaBrinde = {
        brindeId: brinde.id,
        brindeNome: brinde.nome,
        quantidade: Number(quantidade)
      };
      this.encomenda.brindes = [...this.encomenda.brindes, item];
    }
    this.seletorBrindeAberto = false;
    this.filtroBrinde = '';
    this.aba = 'brindes';
  }

  adicionarBrindeSelecionado(): void {
    if (!this.brindeSelecionadoId || this.qtdBrindeNova < 1) {
      this.pushAlert('danger', 'Selecione um brinde e informe a quantidade.');
      return;
    }
    const brinde = this.brindes.find(b => +b.id === +this.brindeSelecionadoId);
    if (!brinde) {
      this.pushAlert('danger', 'Brinde inválido.');
      return;
    }
    this.adicionarBrinde(brinde, Number(this.qtdBrindeNova));
    this.brindeSelecionadoId = null;
    this.qtdBrindeNova = 1;
  }

  alterarQtdBrinde(index: number, delta: number): void {
    if (this.bloqueado) {
      return;
    }
    const item = (this.encomenda.brindes || [])[index];
    if (!item) {
      return;
    }
    const brinde = this.brindes.find(b => +b.id === +item.brindeId);
    const atualOutros = Number(item.quantidade || 0);
    const nova = atualOutros + delta;
    if (nova < 1) {
      this.removerBrinde(index);
      return;
    }
    if (brinde) {
      const disponivel = Number(brinde.estoque || 0) + atualOutros;
      if (nova > disponivel) {
        this.pushAlert('danger',
          `Estoque insuficiente para "${brinde.nome}" (disponível: ${disponivel}).`);
        return;
      }
    }
    item.quantidade = nova;
  }

  removerBrinde(index: number): void {
    if (this.bloqueado) {
      return;
    }
    this.encomenda.brindes = (this.encomenda.brindes || []).filter((_, i) => i !== index);
  }

  qtdBrindeNoCarrinho(brindeId: number): number {
    if (brindeId == null) {
      return 0;
    }
    const item = (this.encomenda.brindes || []).find(i => +i.brindeId === +brindeId);
    return item ? Number(item.quantidade || 0) : 0;
  }

  produtoOfertavel(produto: Produto): boolean {
    return disponivelParaOferta(produto?.status, produto?.dataEstreia);
  }

  subtotalBrutoItem(item: ItemEncomenda): number {
    if (!item) {
      return 0;
    }
    return this.round2(Number(item.precoUnitario || 0) * Number(item.quantidade || 0));
  }

  descontoAbsolutoItem(item: ItemEncomenda): number {
    return this.calcularDesconto(
      this.subtotalBrutoItem(item),
      Number(item?.descontoValor || 0),
      item?.descontoTipo || 'VALOR'
    );
  }

  subtotalLiquidoItem(item: ItemEncomenda): number {
    return Math.max(0, this.round2(this.subtotalBrutoItem(item) - this.descontoAbsolutoItem(item)));
  }

  temDescontoItem(item: ItemEncomenda): boolean {
    return this.descontoAbsolutoItem(item) > 0;
  }

  formatPreco(value: number): string {
    if (value == null) {
      return '—';
    }
    return Number(value).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
  }

  private validarEstoqueBrindes(): boolean {
    for (const item of this.encomenda.brindes || []) {
      const brinde = this.brindes.find(b => +b.id === +item.brindeId);
      if (!brinde) {
        continue;
      }
      const qtd = Number(item.quantidade || 0);
      const disponivel = Number(brinde.estoque || 0) + qtd;
      if (qtd > disponivel) {
        this.pushAlert('danger',
          `Estoque insuficiente para "${brinde.nome}" (disponível: ${disponivel}).`);
        return false;
      }
    }
    return true;
  }

  private carregarCatalogos(): void {
    if (this.carregandoCatalogos) {
      return;
    }
    this.carregandoCatalogos = true;
    this.produtoService.obterTodos().subscribe({
      next: (lista) => {
        this.produtos = (lista || []).slice().sort((a, b) =>
          (a.descricao || '').localeCompare(b.descricao || '', 'pt-BR'));
      },
      error: () => { this.produtos = []; }
    });
    this.brindeService.obterTodos(true).subscribe({
      next: (lista) => {
        this.brindes = (lista || []).slice().sort((a, b) =>
          (a.nome || '').localeCompare(b.nome || '', 'pt-BR'));
        this.carregandoCatalogos = false;
      },
      error: () => {
        this.brindes = [];
        this.carregandoCatalogos = false;
      }
    });
  }

  private calcularDesconto(base: number, valor: number, tipo: TipoDesconto | string): number {
    const b = Number(base || 0);
    const v = Math.max(0, Number(valor || 0));
    if (b <= 0 || v <= 0) {
      return 0;
    }
    let desc = tipo === 'PERCENTUAL' ? (b * v) / 100 : v;
    if (desc > b) {
      desc = b;
    }
    return this.round2(desc);
  }

  private round2(n: number): number {
    return Math.round((Number(n) || 0) * 100) / 100;
  }

  private pushAlert(type: string, msg: string): void {
    this.listAlerts = [{ type, msg, timeout: this.TimeOut }];
  }
}
