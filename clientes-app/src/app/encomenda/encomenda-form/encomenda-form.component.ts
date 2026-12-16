import { Component, HostListener, OnDestroy, OnInit } from '@angular/core';
import { DomSanitizer } from '@angular/platform-browser';
import { ActivatedRoute, Params, Router } from '@angular/router';
import { Observable } from 'rxjs';
import { Alert } from 'src/app/alert';
import { Cliente } from '../../clientes/cliente';
import { ClientesService } from '../../clientes.service';
import { Constants } from 'src/app/shared/constants';
import { OrderFields } from 'src/app/order-fields';
import { MaskUtil } from 'src/app/shared/utils/mask.util';
import { Produto } from '../../produto/produto';
import { disponivelParaOferta, labelStatusProduto } from '../../produto/status-produto';
import { ProdutoService } from '../../produto.service';
import { EncomendaService } from '../../encomenda.service';
import { BrindeService } from '../../brinde.service';
import { Brinde } from '../../brinde/brinde';
import { EnderecoValidacaoService } from 'src/app/endereco-validacao.service';
import { Encomenda, EncomendaBrinde, ItemEncomenda, STATUS_ENCOMENDA_OPCOES, TipoDesconto } from '../encomenda';

@Component({
  selector: 'app-encomenda-form',
  templateUrl: './encomenda-form.component.html',
  styleUrls: ['./encomenda-form.component.css']
})
export class EncomendaFormComponent implements OnInit, OnDestroy {

  encomenda: Encomenda = new Encomenda();
  produtos: Produto[] = [];
  brindes: Brinde[] = [];
  id: number;
  listAlerts: Alert[] = [];
  readonly TimeOut = Constants.TIMEOUT;
  /** FECHADA só via lista (modal de entrega). */
  readonly statusOpcoes = STATUS_ENCOMENDA_OPCOES.filter(o => o.value !== 'FECHADA');

  filtroProduto = '';
  filtroCategoria = '';
  filtroCliente = '';
  filtroBrinde = '';
  filtroBrindeCarrinho = '';
  produtoSelecionadoId: number = null;
  brindeSelecionadoId: number = null;
  qtdNova = 1;
  qtdBrindeNova = 1;
  carregandoProdutos = false;
  carregandoBrindes = false;

  /** Modal grid de clientes (paginação server-side). */
  modalClienteAberto = false;
  /** Modal de busca/inserção de brindes (fora do painel do carrinho). */
  modalBrindeAberto = false;
  /** Zoom da foto do cliente. */
  modalFotoZoom = false;
  fotoZoomSrc: any = null;
  fotoZoomTitulo = 'Foto do cliente';
  fotoZoomAlt = 'Foto do cliente';
  campoPesquisaCliente = '';
  clientesGrid: Cliente[] = [];
  carregandoClientesGrid = false;
  clienteSelecionadoCache: Cliente = null;
  readonly pageSizeCliente = 5;
  configClientePaginate: any = {
    id: 'encClientePaginate',
    itemsPerPage: 5,
    currentPage: 1,
    totalItems: 0
  };
  /** Dummy para o ngx-pagination controlar páginas sem carregar todos os registros. */
  clientePaginateDummy: number[] = [];
  orderFieldsCliente: OrderFields[] = [
    { field: 'nome', sortAsc: true, current: true, arrow: '../assets/arrow-asc.png', index: 0 },
    { field: 'cpf', sortAsc: true, current: false, arrow: '../assets/arrow-asc.png', index: 1 }
  ];
  readonly labelsCliente = {
    previousLabel: '<-Anterior',
    nextLabel: 'Próxima-->'
  };
  readonly maxSizeCliente = 5;
  private imgAsc = '../assets/arrow-asc.png';
  private imgDesc = '../assets/arrow-desc.png';

  carrinhoAberto = false;
  carrinhoAba: 'itens' | 'brindes' = 'itens';
  vitrineAba: 'produtos' | 'brindes' = 'produtos';
  /** UI do desconto: foco no carrinho ou nos itens. */
  descontoModo: 'carrinho' | 'itens' = 'carrinho';
  descontoPainelAberto = false;
  carrinhoDestaque = false;
  modalEnderecoAberto = false;
  problemasEndereco: string[] = [];
  private objectUrls: string[] = [];
  private carrinhoDestaqueTimer: any = null;
  /** Detecção manual: dblclick nativo falha em button no Chrome. */
  private ultimoCliqueProdutoId: number = null;
  private ultimoCliqueProdutoEm = 0;
  private ultimoCliqueBrindeId: number = null;
  private ultimoCliqueBrindeEm = 0;

  constructor(
    private service: EncomendaService,
    private clientesService: ClientesService,
    private produtoService: ProdutoService,
    private brindeService: BrindeService,
    private sanitizer: DomSanitizer,
    private router: Router,
    private activatedRoute: ActivatedRoute,
    private enderecoValidacao: EnderecoValidacaoService
  ) {
    this.encomenda.status = 'ABERTA';
    this.encomenda.itens = [];
    this.encomenda.brindes = [];
    this.encomenda.descontoValor = 0;
    this.encomenda.descontoTipo = 'VALOR';
    this.encomenda.dataRetirada = this.toDatetimeLocal(new Date().toISOString());
  }

  ngOnInit(): void {
    this.carregarProdutos();
    this.carregarBrindes();
    const params: Observable<Params> = this.activatedRoute.params;
    params.subscribe(urlParams => {
      this.id = urlParams['id'] ? +urlParams['id'] : null;
      if (this.id) {
        this.service.obterPorId(this.id).subscribe({
          next: (res) => {
            this.encomenda = res;
            this.encomenda.itens = (res.itens || []).map(i => ({
              ...i,
              descontoValor: Number(i.descontoValor || 0),
              descontoTipo: (i.descontoTipo === 'PERCENTUAL' ? 'PERCENTUAL' : 'VALOR') as TipoDesconto
            }));
            this.encomenda.brindes = res.brindes || [];
            this.encomenda.descontoValor = Number(res.descontoValor || 0);
            this.encomenda.descontoTipo = res.descontoTipo === 'PERCENTUAL' ? 'PERCENTUAL' : 'VALOR';
            // Mantém painel fechado ao abrir: libera altura para os itens do carrinho.
            this.descontoPainelAberto = false;
            this.descontoModo = this.temDescontoItens() ? 'itens' : 'carrinho';
            this.filtroCliente = res.clienteNome || this.filtroCliente || '';
            if (this.encomenda.dataRetirada) {
              this.encomenda.dataRetirada = this.toDatetimeLocal(this.encomenda.dataRetirada);
            } else {
              this.encomenda.dataRetirada = this.toDatetimeLocal(new Date().toISOString());
            }
            if (this.encomenda.clienteId) {
              this.carregarClienteSelecionado(+this.encomenda.clienteId);
            }
          },
          error: () => this.pushAlert('danger', 'Encomenda não encontrada.')
        });
      }
    });
  }

  ngOnDestroy(): void {
    this.objectUrls.forEach(url => URL.revokeObjectURL(url));
    if (this.carrinhoDestaqueTimer) {
      clearTimeout(this.carrinhoDestaqueTimer);
      this.carrinhoDestaqueTimer = null;
    }
  }

  get categorias(): string[] {
    return Array.from(
      new Set((this.produtos || []).map(p => (p.categoria || 'Outros').trim() || 'Outros'))
    ).sort((a, b) => a.localeCompare(b, 'pt-BR'));
  }

  get produtosFiltrados(): Produto[] {
    const termo = (this.filtroProduto || '').trim().toLowerCase();
    let lista = this.produtos || [];
    if (this.filtroCategoria) {
      lista = lista.filter(p => ((p.categoria || 'Outros').trim() || 'Outros') === this.filtroCategoria);
    }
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

  get produtoSelecionado(): Produto | null {
    if (!this.produtoSelecionadoId) {
      return null;
    }
    return this.produtos.find(p => +p.id === +this.produtoSelecionadoId) || null;
  }

  get subtotalBruto(): number {
    return (this.encomenda.itens || []).reduce((acc, item) => {
      return acc + this.subtotalBrutoItem(item);
    }, 0);
  }

  get totalDescontoItens(): number {
    return (this.encomenda.itens || []).reduce((acc, item) => {
      return acc + this.descontoAbsolutoItem(item);
    }, 0);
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

  get brindesFiltrados(): Brinde[] {
    return this.filtrarBrindes(this.filtroBrinde);
  }

  get brindesCarrinhoFiltrados(): Brinde[] {
    return this.filtrarBrindes(this.filtroBrindeCarrinho);
  }

  get brindeSelecionado(): Brinde | null {
    if (!this.brindeSelecionadoId) {
      return null;
    }
    return this.brindes.find(b => +b.id === +this.brindeSelecionadoId) || null;
  }

  get totalUnidadesCarrinho(): number {
    return this.totalItens + this.totalBrindes;
  }

  get clienteSelecionado(): Cliente | null {
    if (!this.encomenda?.clienteId) {
      return null;
    }
    if (this.clienteSelecionadoCache && +this.clienteSelecionadoCache.id === +this.encomenda.clienteId) {
      return this.clienteSelecionadoCache;
    }
    return null;
  }

  abrirModalCliente(): void {
    this.modalClienteAberto = true;
    this.campoPesquisaCliente = '';
    this.configClientePaginate.currentPage = 1;
    this.carregarClientesGrid(1);
  }

  fecharModalCliente(): void {
    this.modalClienteAberto = false;
  }

  pesquisarClientesGrid(): void {
    this.configClientePaginate.currentPage = 1;
    this.carregarClientesGrid(1);
  }

  onClientePageChange(page: number): void {
    this.carregarClientesGrid(page);
  }

  onSortCliente(column: string): void {
    this.orderFieldsCliente.forEach(o => o.current = false);
    const idx = this.orderFieldsCliente.findIndex(o => o.field === column);
    if (idx < 0) {
      return;
    }
    const field = this.orderFieldsCliente[idx];
    field.sortAsc = !field.sortAsc;
    field.current = true;
    field.arrow = field.sortAsc ? this.imgAsc : this.imgDesc;
    const isAsc = field.sortAsc;
    this.clientesGrid = [...this.clientesGrid].sort((a, b) => {
      const va = (a as any)[column] || '';
      const vb = (b as any)[column] || '';
      const res = va < vb ? -1 : va > vb ? 1 : 0;
      return isAsc ? res : -res;
    });
  }

  selecionarCliente(cliente: Cliente): void {
    if (!cliente?.id) {
      return;
    }
    this.encomenda.clienteId = cliente.id;
    this.filtroCliente = cliente.nome || '';
    this.clienteSelecionadoCache = cliente;
    this.carregarFotoCliente(cliente);
    this.modalClienteAberto = false;
  }

  limparCliente(): void {
    this.encomenda.clienteId = null;
    this.filtroCliente = '';
    this.clienteSelecionadoCache = null;
    this.fecharZoomFoto();
  }

  abrirZoomFotoCliente(cliente?: Cliente | null, event?: Event): void {
    if (event) {
      event.stopPropagation();
      event.preventDefault();
    }
    const alvo = cliente || this.clienteSelecionado;
    const foto = alvo?.fotoUrl;
    if (!foto) {
      return;
    }
    const nome = (alvo?.nome || this.filtroCliente || 'Cliente').trim();
    this.fotoZoomSrc = foto;
    this.fotoZoomTitulo = nome;
    this.fotoZoomAlt = 'Foto de ' + nome;
    this.modalFotoZoom = true;
  }

  fecharZoomFoto(): void {
    this.modalFotoZoom = false;
    this.fotoZoomSrc = null;
  }

  inicialCliente(nome: string): string {
    return ((nome || '?').trim().charAt(0) || '?').toUpperCase();
  }

  formatCpf(cpf: string): string {
    return MaskUtil.applyCpf(cpf);
  }

  private carregarClientesGrid(page: number): void {
    this.carregandoClientesGrid = true;
    const apiPage = Math.max(0, page - 1);
    this.clientesService
      .obterPesquisaPaginada(apiPage, this.pageSizeCliente, (this.campoPesquisaCliente || '').trim())
      .subscribe({
        next: (res) => {
          this.clientesGrid = res?.content || [];
          const total = res?.totalElements != null ? +res.totalElements : this.clientesGrid.length;
          this.configClientePaginate = {
            ...this.configClientePaginate,
            currentPage: page,
            itemsPerPage: this.pageSizeCliente,
            totalItems: total
          };
          this.clientePaginateDummy = total > 0 ? Array(total).fill(0) : [];
          const sortAtual = this.orderFieldsCliente.find(o => o.current) || this.orderFieldsCliente[0];
          if (sortAtual) {
            // reaplica ordenação da página atual
            const isAsc = sortAtual.sortAsc;
            const col = sortAtual.field;
            this.clientesGrid = [...this.clientesGrid].sort((a, b) => {
              const va = (a as any)[col] || '';
              const vb = (b as any)[col] || '';
              const resCmp = va < vb ? -1 : va > vb ? 1 : 0;
              return isAsc ? resCmp : -resCmp;
            });
          }
          this.clientesGrid.forEach(c => this.carregarFotoCliente(c));
          this.carregandoClientesGrid = false;
        },
        error: () => {
          this.clientesGrid = [];
          this.clientePaginateDummy = [];
          this.configClientePaginate.totalItems = 0;
          this.carregandoClientesGrid = false;
          this.pushAlert('danger', 'Não foi possível carregar os clientes.');
        }
      });
  }

  private carregarClienteSelecionado(id: number): void {
    this.clientesService.getClienteById(id).subscribe({
      next: (c) => {
        this.clienteSelecionadoCache = c;
        this.filtroCliente = c?.nome || this.filtroCliente || '';
        this.carregarFotoCliente(c);
      },
      error: () => { /* mantém nome da encomenda */ }
    });
  }

  private carregarFotoCliente(cliente: Cliente): void {
    if (!cliente?.id || cliente.fotoUrl) {
      return;
    }
    this.clientesService.obterFoto(cliente.id).subscribe({
      next: (blob) => {
        if (!blob || blob.size === 0) {
          cliente.fotoUrl = null;
          return;
        }
        const objectUrl = URL.createObjectURL(blob);
        this.objectUrls.push(objectUrl);
        cliente.fotoUrl = this.sanitizer.bypassSecurityTrustUrl(objectUrl);
        if (this.clienteSelecionadoCache && +this.clienteSelecionadoCache.id === +cliente.id) {
          this.clienteSelecionadoCache.fotoUrl = cliente.fotoUrl;
        }
      },
      error: () => {
        cliente.fotoUrl = null;
      }
    });
  }

  selecionarProduto(produto: Produto): void {
    if (!produto?.id) {
      return;
    }
    const agora = Date.now();
    const mesmoProduto = this.ultimoCliqueProdutoId != null
      && +this.ultimoCliqueProdutoId === +produto.id;
    const duplo = mesmoProduto && (agora - this.ultimoCliqueProdutoEm) < 400;
    this.ultimoCliqueProdutoId = +produto.id;
    this.ultimoCliqueProdutoEm = agora;
    this.produtoSelecionadoId = +produto.id;
    if (duplo) {
      this.adicionarViaDuploClique(null, produto);
    }
  }

  /** Duplo clique no card: inclui 1 unidade e destaca o carrinho. */
  adicionarViaDuploClique(event: Event | null, produto: Produto): void {
    if (event) {
      event.preventDefault();
      event.stopPropagation();
    }
    if (!produto?.id) {
      return;
    }
    if (!this.produtoOfertavel(produto)) {
      this.pushAlert('danger', 'Produto indisponível para o pedido.');
      return;
    }
    this.produtoSelecionadoId = +produto.id;
    this.incluirProduto(produto, 1);
    this.carrinhoAba = 'itens';
    this.abrirCarrinho('itens');
    this.ultimoCliqueProdutoId = null;
    this.ultimoCliqueProdutoEm = 0;
  }

  limparSelecaoProduto(): void {
    this.produtoSelecionadoId = null;
    this.qtdNova = 1;
  }

  selecionarCategoria(cat: string): void {
    this.filtroCategoria = this.filtroCategoria === cat ? '' : cat;
  }

  fotoDoItem(item: ItemEncomenda): any {
    const prod = this.produtos.find(p => +p.id === +item.produtoId);
    return prod?.fotoUrl || null;
  }

  adicionarItem(): void {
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

  incluirProduto(produto: Produto, quantidade: number): void {
    if (!produto?.id || quantidade < 1) {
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
  }

  alterarQtdItem(index: number, delta: number): void {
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
    this.encomenda.itens = this.encomenda.itens.filter((_, i) => i !== index);
  }

  abrirCarrinho(aba: 'itens' | 'brindes' = this.carrinhoAba): void {
    this.carrinhoAba = aba;
    // Drawer só no mobile; no desktop o carrinho lateral já está visível.
    if (typeof window !== 'undefined' && window.innerWidth < 992) {
      this.carrinhoAberto = true;
    } else {
      this.carrinhoAberto = false;
      this.pulsarCarrinho();
    }
  }

  /** Abre o modal de brindes (busca/inserção), sem lotar o painel do carrinho. */
  abrirSeletorBrindes(): void {
    this.abrirModalBrinde();
  }

  abrirModalBrinde(): void {
    this.filtroBrindeCarrinho = '';
    this.modalBrindeAberto = true;
    setTimeout(() => {
      const el = document.getElementById('encCampoPesquisaBrinde');
      if (el) {
        (el as HTMLInputElement).focus();
      }
    }, 0);
  }

  fecharModalBrinde(): void {
    this.modalBrindeAberto = false;
  }

  fecharCarrinho(): void {
    this.carrinhoAberto = false;
  }

  qtdBrindeNoCarrinho(brindeId: number): number {
    if (brindeId == null) {
      return 0;
    }
    const item = (this.encomenda.brindes || []).find(i => +i.brindeId === +brindeId);
    return item ? Number(item.quantidade || 0) : 0;
  }

  private pulsarCarrinho(): void {
    this.carrinhoDestaque = true;
    if (this.carrinhoDestaqueTimer) {
      clearTimeout(this.carrinhoDestaqueTimer);
    }
    this.carrinhoDestaqueTimer = setTimeout(() => {
      this.carrinhoDestaque = false;
      this.carrinhoDestaqueTimer = null;
    }, 700);
  }

  @HostListener('document:keydown.escape')
  onEscapeCarrinho(): void {
    if (this.modalBrindeAberto) {
      this.fecharModalBrinde();
      return;
    }
    if (this.modalClienteAberto) {
      this.fecharModalCliente();
      return;
    }
    if (this.carrinhoAberto) {
      this.fecharCarrinho();
    }
  }

  adicionarBrindeDoCarrinho(brinde: Brinde): void {
    if (!brinde?.id) {
      return;
    }
    if ((brinde.estoque || 0) < 1) {
      this.pushAlert('danger', `Sem estoque para "${brinde.nome}".`);
      return;
    }
    this.brindeSelecionadoId = +brinde.id;
    this.qtdBrindeNova = 1;
    const antes = this.totalBrindes;
    this.adicionarBrinde();
    if (this.totalBrindes > antes) {
      this.pulsarCarrinho();
    }
  }

  selecionarBrinde(brinde: Brinde): void {
    if (!brinde?.id) {
      return;
    }
    if ((brinde.estoque || 0) < 1) {
      this.pushAlert('danger', `Sem estoque para "${brinde.nome}".`);
      return;
    }
    const agora = Date.now();
    const mesmo = this.ultimoCliqueBrindeId != null
      && +this.ultimoCliqueBrindeId === +brinde.id;
    const duplo = mesmo && (agora - this.ultimoCliqueBrindeEm) < 400;
    this.ultimoCliqueBrindeId = +brinde.id;
    this.ultimoCliqueBrindeEm = agora;
    this.brindeSelecionadoId = +brinde.id;
    this.qtdBrindeNova = 1;
    if (duplo) {
      this.adicionarBrindeDoCarrinho(brinde);
      this.carrinhoAba = 'itens';
      this.abrirCarrinho('itens');
      this.ultimoCliqueBrindeId = null;
      this.ultimoCliqueBrindeEm = 0;
    }
  }

  limparSelecaoBrinde(): void {
    this.brindeSelecionadoId = null;
    this.qtdBrindeNova = 1;
  }

  adicionarBrinde(): void {
    if (!this.brindeSelecionadoId || this.qtdBrindeNova < 1) {
      this.pushAlert('danger', 'Selecione um brinde e informe a quantidade.');
      return;
    }
    const brinde = this.brindes.find(b => +b.id === +this.brindeSelecionadoId);
    if (!brinde) {
      this.pushAlert('danger', 'Brinde inválido.');
      return;
    }
    const atual = (this.encomenda.brindes || [])
      .filter(i => +i.brindeId === +brinde.id)
      .reduce((acc, i) => acc + Number(i.quantidade || 0), 0);
    const desejado = atual + Number(this.qtdBrindeNova);
    // Em edição, o estoque da API já descontou o que está neste pedido.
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
      existente.quantidade = Number(existente.quantidade) + Number(this.qtdBrindeNova);
    } else {
      const item: EncomendaBrinde = {
        brindeId: brinde.id,
        brindeNome: brinde.nome,
        quantidade: Number(this.qtdBrindeNova)
      };
      this.encomenda.brindes = [...this.encomenda.brindes, item];
    }
    this.brindeSelecionadoId = null;
    this.qtdBrindeNova = 1;
  }

  removerBrinde(index: number): void {
    this.encomenda.brindes = (this.encomenda.brindes || []).filter((_, i) => i !== index);
  }

  alterarQtdBrinde(index: number, delta: number): void {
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

  fotoDoBrinde(item: EncomendaBrinde): any {
    const brinde = this.brindes.find(b => +b.id === +item.brindeId);
    return brinde?.fotoUrl || null;
  }

  private filtrarBrindes(filtro: string): Brinde[] {
    const termo = (filtro || '').trim().toLowerCase();
    let lista = (this.brindes || []).filter(b => b.ativo !== false);
    if (termo) {
      lista = lista.filter(b =>
        `${b.nome || ''} ${b.descricao || ''}`.toLowerCase().includes(termo)
      );
    }
    return lista.slice().sort((a, b) => (a.nome || '').localeCompare(b.nome || '', 'pt-BR'));
  }

  statusLabel(produto: Produto): string {
    return labelStatusProduto(produto?.status);
  }

  produtoOfertavel(produto: Produto): boolean {
    return disponivelParaOferta(produto?.status, produto?.dataEstreia);
  }

  onSubmit(): void {
    if (!this.encomenda.clienteId) {
      this.pushAlert('danger', 'Selecione o cliente.');
      return;
    }
    if (!this.encomenda.itens?.length) {
      this.pushAlert('danger', 'Inclua ao menos um item.');
      return;
    }

    this.validarEnderecoCliente(+this.encomenda.clienteId, () => this.persistirEncomenda());
  }

  fecharModalEndereco(): void {
    this.modalEnderecoAberto = false;
  }

  irCorrigirCliente(clienteId: number): void {
    this.modalEnderecoAberto = false;
    if (clienteId) {
      this.router.navigate(['/clientes/form', clienteId]);
    }
  }

  private validarEnderecoCliente(clienteId: number, onOk: () => void): void {
    const aplicar = (cliente: Cliente) => {
      this.clienteSelecionadoCache = cliente;
      this.enderecoValidacao.validarParaEntrega(cliente).subscribe(resultado => {
        if (!resultado.valido) {
          this.problemasEndereco = resultado.problemas || [];
          this.modalEnderecoAberto = true;
          return;
        }
        onOk();
      });
    };

    if (this.clienteSelecionadoCache && +this.clienteSelecionadoCache.id === +clienteId) {
      aplicar(this.clienteSelecionadoCache);
      return;
    }
    this.clientesService.getClienteById(clienteId).subscribe({
      next: (c) => aplicar(c),
      error: () => this.pushAlert('danger', 'Não foi possível carregar o cliente para validar o endereço.')
    });
  }

  private persistirEncomenda(): void {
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

    const req$ = this.id
      ? this.service.atualizar(payload)
      : this.service.salvar(payload);

    req$.subscribe({
      next: (res) => {
        this.pushAlert('success', res?.infoResponseDTO?.mensagem || 'Encomenda salva.');
        const idSalvo = res?.id != null ? +res.id : (this.id ? +this.id : null);
        const status = res?.status || this.encomenda?.status || 'ABERTA';
        const lembrar = idSalvo
          && status !== 'FECHADA'
          && status !== 'CANCELADA'
          && status !== 'ENTREGUE';
        setTimeout(() => {
          this.router.navigate(['/encomenda/lista'], lembrar
            ? { queryParams: { lembrarFechar: idSalvo } }
            : {});
        }, 700);
      },
      error: (err) => this.pushAlert('danger', err?.error?.message || 'Erro ao salvar encomenda.')
    });
  }

  voltar(): void {
    this.router.navigate(['/encomenda/lista']);
  }

  togglePainelDesconto(): void {
    this.descontoPainelAberto = !this.descontoPainelAberto;
  }

  setDescontoModo(modo: 'carrinho' | 'itens'): void {
    this.descontoModo = modo;
    this.descontoPainelAberto = true;
  }

  setDescontoTipoCarrinho(tipo: TipoDesconto): void {
    this.encomenda.descontoTipo = tipo;
    if (tipo === 'PERCENTUAL' && Number(this.encomenda.descontoValor || 0) > 100) {
      this.encomenda.descontoValor = 100;
    }
  }

  setDescontoTipoItem(item: ItemEncomenda, tipo: TipoDesconto): void {
    if (!item) {
      return;
    }
    item.descontoTipo = tipo;
    if (tipo === 'PERCENTUAL' && Number(item.descontoValor || 0) > 100) {
      item.descontoValor = 100;
    }
  }

  onDescontoCarrinhoChange(raw: any): void {
    let v = Number(raw);
    if (!Number.isFinite(v) || v < 0) {
      v = 0;
    }
    if ((this.encomenda.descontoTipo || 'VALOR') === 'PERCENTUAL' && v > 100) {
      v = 100;
    }
    this.encomenda.descontoValor = v;
  }

  onDescontoItemChange(item: ItemEncomenda, raw: any): void {
    if (!item) {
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

  limparDescontos(): void {
    this.encomenda.descontoValor = 0;
    this.encomenda.descontoTipo = 'VALOR';
    (this.encomenda.itens || []).forEach(i => {
      i.descontoValor = 0;
      i.descontoTipo = 'VALOR';
    });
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

  temDescontoItens(): boolean {
    return this.totalDescontoItens > 0;
  }

  temAlgumDesconto(): boolean {
    return this.totalEconomia > 0;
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

  formatPreco(value: number): string {
    if (value == null) {
      return '—';
    }
    return Number(value).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
  }

  private carregarProdutos(): void {
    this.carregandoProdutos = true;
    this.produtoService.obterTodos().subscribe({
      next: (lista) => {
        this.produtos = (lista || []).slice().sort((a, b) =>
          (a.descricao || '').localeCompare(b.descricao || '', 'pt-BR'));
        this.carregarMiniaturas(this.produtos);
        this.carregandoProdutos = false;
      },
      error: () => {
        this.produtos = [];
        this.carregandoProdutos = false;
      }
    });
  }

  private carregarBrindes(): void {
    this.carregandoBrindes = true;
    this.brindeService.obterTodos(true).subscribe({
      next: (lista) => {
        this.brindes = (lista || []).slice().sort((a, b) =>
          (a.nome || '').localeCompare(b.nome || '', 'pt-BR'));
        this.carregarFotosBrindes(this.brindes);
        this.carregandoBrindes = false;
      },
      error: () => {
        this.brindes = [];
        this.carregandoBrindes = false;
      }
    });
  }

  private carregarMiniaturas(produtos: Produto[]): void {
    (produtos || []).forEach(produto => {
      if (!produto?.id) {
        return;
      }
      this.produtoService.obterImagemPrincipal(produto.id).subscribe({
        next: (blob: Blob) => {
          if (!blob || blob.size === 0 || (blob.type && !blob.type.startsWith('image/'))) {
            produto.fotoUrl = null;
            return;
          }
          const objectUrl = URL.createObjectURL(blob);
          this.objectUrls.push(objectUrl);
          produto.fotoUrl = this.sanitizer.bypassSecurityTrustUrl(objectUrl);
        },
        error: () => produto.fotoUrl = null
      });
    });
  }

  private carregarFotosBrindes(lista: Brinde[]): void {
    (lista || []).forEach(brinde => {
      if (!brinde?.id || !brinde.temFoto) {
        brinde.fotoUrl = null;
        return;
      }
      this.brindeService.obterFoto(brinde.id).subscribe({
        next: (blob: Blob) => {
          if (!blob || blob.size === 0) {
            brinde.fotoUrl = null;
            return;
          }
          const objectUrl = URL.createObjectURL(blob);
          this.objectUrls.push(objectUrl);
          brinde.fotoUrl = this.sanitizer.bypassSecurityTrustUrl(objectUrl);
        },
        error: () => brinde.fotoUrl = null
      });
    });
  }

  private toDatetimeLocal(value: string): string {
    const d = new Date(value);
    if (!Number.isFinite(d.getTime())) {
      return '';
    }
    const pad = (n: number) => String(n).padStart(2, '0');
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`;
  }

  private pushAlert(type: string, msg: string): void {
    this.listAlerts = [{ type, msg, timeout: this.TimeOut }];
  }
}
