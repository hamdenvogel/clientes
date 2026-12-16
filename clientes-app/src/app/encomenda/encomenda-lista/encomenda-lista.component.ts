import { HttpErrorResponse } from '@angular/common/http';
import { Component, HostListener, OnDestroy, OnInit } from '@angular/core';
import { DomSanitizer, SafeUrl } from '@angular/platform-browser';
import { ActivatedRoute, Router } from '@angular/router';
import { Alert } from 'src/app/alert';
import { CobrancaService } from 'src/app/cobranca.service';
import { Cobranca, MeioPagamento, labelStatusCobranca } from 'src/app/cobranca/cobranca';
import { EntregaService } from 'src/app/entrega.service';
import {
  Entrega,
  StatusEntrega,
  TIMELINE_ENTREGA_IFOOD,
  TIPO_ENTREGA_OPCOES,
  TipoEntrega,
  labelStatusEntrega,
  labelTipoEntrega
} from 'src/app/entrega/entrega';
import { ParceiroEntregaPerfil, perfilParceiroPorNome } from 'src/app/entrega/parceiro-entrega';
import { OrderFields } from 'src/app/order-fields';
import { Constants } from 'src/app/shared/constants';
import { EnderecoValidacaoService } from 'src/app/endereco-validacao.service';
import { ClientesService } from '../../clientes.service';
import { EncomendaService } from '../../encomenda.service';
import { Encomenda, labelStatusEncomenda, STATUS_ENCOMENDA_OPCOES, StatusEncomenda } from '../encomenda';

@Component({
  selector: 'app-encomenda-lista',
  templateUrl: './encomenda-lista.component.html',
  styleUrls: ['./encomenda-lista.component.css']
})
export class EncomendaListaComponent implements OnInit, OnDestroy {

  encomendas: Encomenda[] = [];
  loading = true;
  listAlerts: Alert[] = [];
  filtroCliente = '';
  clienteFiltroId: number = null;
  listaClientesAberta = false;
  /**
   * Padrão "Em operação": abertas + fechadas ainda pendentes (pagamento/retirada/entrega).
   * Evita o pedido "sumir" ao fechar o modal de retirada na loja.
   */
  filtroStatus: StatusEncomenda | '' | 'EM_OPERACAO' = 'EM_OPERACAO';
  readonly TimeOut = Constants.TIMEOUT;
  readonly statusOpcoes = STATUS_ENCOMENDA_OPCOES;
  readonly tipoEntregaOpcoes = TIPO_ENTREGA_OPCOES;
  readonly timelineIfood = TIMELINE_ENTREGA_IFOOD;
  /** Autocomplete: só busca após digitar; limita resultados na tela. */
  readonly minCharsCliente = 2;
  readonly maxSugestoesCliente = 8;
  private clientesIndex: Array<{ id: number; nome: string; cpf?: string; qtd: number }> = [];
  /** Destaque temporário na linha após fechar o fluxo com pendência. */
  destaquePedidoId: number = null;
  private destaquePedidoTimer: any = null;

  /** Painel de ajuste rápido (itens/brindes/desconto) na lista. */
  ajusteEncomendaId: number = null;

  /** Grid dedicada: pedidos aguardando retirada na loja. */
  painelRetiradaAberto = true;
  filtroRetirada = '';
  pageRetirada = 1;
  readonly pageSizeRetirada = 5;
  readonly maxSizeRetirada = 5;
  readonly labelsRetirada = {
    previousLabel: '<-Anterior',
    nextLabel: 'Próxima-->'
  };
  /** Dummy para ngx-pagination (desktop + mobile compartilham a mesma página). */
  retiradaPaginateDummy: number[] = [];
  private readonly imgAsc = '../assets/arrow-asc.png';
  private readonly imgDesc = '../assets/arrow-desc.png';
  orderFieldsRetirada: OrderFields[] = [
    { field: 'id', sortAsc: false, current: true, arrow: '../assets/arrow-desc.png', index: 0 },
    { field: 'clienteNome', sortAsc: true, current: false, arrow: '../assets/arrow-asc.png', index: 1 },
    { field: 'dataRetirada', sortAsc: true, current: false, arrow: '../assets/arrow-asc.png', index: 2 },
    { field: 'total', sortAsc: true, current: false, arrow: '../assets/arrow-asc.png', index: 3 }
  ];

  /** Paginação client-side da tabela. */
  page = 1;
  readonly pageSize = 4;
  readonly maxSize = 7;
  readonly labels = {
    previousLabel: '<-Anterior',
    nextLabel: 'Próxima-->',
    screenReaderPaginationLabel: 'Paginação',
    screenReaderPageLabel: 'página',
    screenReaderCurrentLabel: 'Você está na página'
  };

  cobrancas: { [encomendaId: number]: Cobranca | null } = {};
  cobrancaLoading: { [encomendaId: number]: boolean } = {};
  entregas: { [encomendaId: number]: Entrega | null } = {};
  entregaLoading: { [encomendaId: number]: boolean } = {};
  /** Erro ao carregar entrega (auth/rede/404) — evita “não encontrada” genérico. */
  entregaErro: { [encomendaId: number]: string | null } = {};
  private entregaRequestSeq: { [encomendaId: number]: number } = {};
  /** Posição animada da moto (lerp suave até o ponto do backend). */
  motoDisplay: { [encomendaId: number]: { lat: number; lng: number } } = {};
  painelAbertoId: number = null;
  painelEntregaId: number = null;
  /** Modal centralizado do fluxo (resumo / pagamento / entrega). */
  fluxoId: number = null;
  fluxoAba: 'resumo' | 'pagamento' | 'entrega' = 'resumo';
  /** Animação pós-pagamento → entrega. */
  posPagamentoHighlight = false;
  entregaRevealAnim = false;
  private posPagamentoTimer: any = null;
  /** Modal estilo iFood do parceiro. */
  parceiroModal: ParceiroEntregaPerfil = null;
  modalEnderecoAberto = false;
  problemasEndereco: string[] = [];
  clienteEnderecoNome: string = null;
  clienteEnderecoId: number = null;
  pixQr: { [cobrancaId: number]: SafeUrl | null } = {};
  boletoBarcode: { [cobrancaId: number]: SafeUrl | null } = {};
  /** Cache de foto de perfil por clienteId (null = sem foto / falha). */
  fotosCliente: { [clienteId: number]: SafeUrl | null } = {};
  private fotosClienteLoading = new Set<number>();
  private objectUrls: string[] = [];
  private rastreioTimer: any = null;
  private motoAnimTimer: any = null;

  modalFecharAberto = false;
  encomendaFechando: Encomenda = null;
  tipoEntregaEscolhido: TipoEntrega = 'RETIRADA_LOJA';
  fechando = false;
  statusSelectSnapshot: { [id: number]: StatusEncomenda } = {};

  modalExcluirAberto = false;
  encomendaExcluindo: Encomenda = null;
  excluindo = false;

  modalCancelarAberto = false;
  encomendaCancelando: Encomenda = null;
  motivoCancelamento = '';
  cancelando = false;

  /** Lembrete pós-criação: "Pode fechar o pedido?" */
  modalLembrarFecharAberto = false;
  encomendaLembrar: Encomenda = null;
  private lembrarFecharIdPendente: number = null;

  constructor(
    private service: EncomendaService,
    private cobrancaService: CobrancaService,
    private entregaService: EntregaService,
    private clientesService: ClientesService,
    private enderecoValidacao: EnderecoValidacaoService,
    private sanitizer: DomSanitizer,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.route.queryParams.subscribe(params => {
      const raw = params['lembrarFechar'];
      this.lembrarFecharIdPendente = raw != null && raw !== '' ? +raw : null;
      if (this.lembrarFecharIdPendente && this.encomendas?.length) {
        this.tentarAbrirLembreteFechar();
      }
    });
    this.carregar();
  }

  ngOnDestroy(): void {
    this.objectUrls.forEach(url => URL.revokeObjectURL(url));
    this.pararRastreioPolling();
    this.pararMotoAnim();
    this.limparPosPagamentoTimer();
    this.limparDestaquePedido();
  }

  /** Termo digitado é suficiente para disparar o autocomplete. */
  get clienteBuscaPronta(): boolean {
    const termo = (this.filtroCliente || '').trim();
    if (!termo || this.clienteFiltroId != null) {
      return false;
    }
    const digits = termo.replace(/\D/g, '');
    return termo.length >= this.minCharsCliente || digits.length >= 3;
  }

  get clientesSugestoes(): Array<{ id: number; nome: string; cpf?: string; qtd: number }> {
    if (!this.clienteBuscaPronta) {
      return [];
    }
    const termo = (this.filtroCliente || '').trim().toLowerCase();
    const digits = termo.replace(/\D/g, '');
    return this.clientesIndex
      .filter(c => {
        const nome = (c.nome || '').toLowerCase();
        const cpf = (c.cpf || '').replace(/\D/g, '');
        return nome.includes(termo) || (digits.length > 0 && cpf.includes(digits));
      })
      .slice(0, this.maxSugestoesCliente);
  }

  get filtradas(): Encomenda[] {
    const termo = (this.filtroCliente || '').trim().toLowerCase();
    const digits = termo.replace(/\D/g, '');
    return (this.encomendas || []).filter(item => {
      if (!this.passaFiltroStatus(item)) {
        return false;
      }
      if (this.clienteFiltroId != null) {
        return +item.clienteId === +this.clienteFiltroId;
      }
      if (!termo) {
        return true;
      }
      const nome = (item.clienteNome || '').toLowerCase();
      const cpf = (item.clienteCpf || '').replace(/\D/g, '');
      return nome.includes(termo) || (digits.length > 0 && cpf.includes(digits));
    });
  }

  private passaFiltroStatus(item: Encomenda): boolean {
    if (!this.filtroStatus) {
      return true;
    }
    if (this.filtroStatus === 'EM_OPERACAO') {
      return this.pedidoEmOperacao(item);
    }
    return item.status === this.filtroStatus;
  }

  /** Pedido ainda exige ação da loja (produção, pagamento, retirada ou entrega). */
  pedidoEmOperacao(item: Encomenda): boolean {
    if (!item?.status || item.status === 'CANCELADA' || item.status === 'ENTREGUE') {
      return false;
    }
    if (item.status !== 'FECHADA') {
      return true;
    }
    const id = +item.id;
    // Sem cobrança/entrega resolvidas, não classificar — evita a grid “sumir” aos poucos.
    if (!(id in this.cobrancas) || !(id in this.entregas)) {
      return false;
    }
    if (!this.isCobrancaPaga(id)) {
      return true;
    }
    return this.entregaAindaPendente(id);
  }

  entregaAindaPendente(encomendaId: number): boolean {
    const id = +encomendaId;
    if (!(id in this.entregas)) {
      // Ainda não carregou: indeterminado (o loading da lista cobre o filtro inicial).
      return false;
    }
    const ent = this.entregas[id];
    if (!ent) {
      // Carregou e não há entrega → não pendente.
      return false;
    }
    if (ent.status === 'RETIRADA' || ent.status === 'ENTREGUE' || ent.status === 'CANCELADA') {
      return false;
    }
    return true;
  }

  aguardandoRetiradaLoja(encomendaId: number): boolean {
    const ent = this.entregas[encomendaId];
    return !!ent && ent.tipo === 'RETIRADA_LOJA' && ent.status === 'AGUARDANDO_RETIRADA';
  }

  /** Só libera “Retirou” depois do pagamento confirmado. */
  podeConfirmarRetirada(encomendaId: number): boolean {
    return this.aguardandoRetiradaLoja(encomendaId) && this.isCobrancaPaga(encomendaId);
  }

  /** No balcão, mas ainda falta pagar. */
  retiradaBloqueadaPorPagamento(encomendaId: number): boolean {
    return this.aguardandoRetiradaLoja(encomendaId) && !this.isCobrancaPaga(encomendaId);
  }

  /** KPIs e totais seguem o mesmo recorte da tabela (status + cliente). */
  get totalFiltrado(): number {
    return this.filtradas.length;
  }

  get totalGeral(): number {
    return (this.filtradas || []).reduce((acc, e) => acc + Number(e.total || 0), 0);
  }

  get emAndamento(): number {
    return (this.filtradas || []).filter(e => this.pedidoEmOperacao(e)).length;
  }

  get qtdAguardandoRetirada(): number {
    return this.pedidosAguardandoRetirada.length;
  }

  /** Base da grid de balcão (só RETIRADA_LOJA + AGUARDANDO_RETIRADA). */
  get pedidosAguardandoRetirada(): Encomenda[] {
    return (this.encomendas || []).filter(e => this.aguardandoRetiradaLoja(e.id));
  }

  /** Grid filtrada + ordenada (fonte da paginação). */
  get pedidosRetiradaGrid(): Encomenda[] {
    const termo = (this.filtroRetirada || '').trim().toLowerCase();
    const digits = termo.replace(/\D/g, '');
    let lista = this.pedidosAguardandoRetirada;

    if (termo) {
      lista = lista.filter(e => {
        const nome = (e.clienteNome || '').toLowerCase();
        const cpf = (e.clienteCpf || '').replace(/\D/g, '');
        const id = String(e.id || '');
        return nome.includes(termo)
          || id.includes(termo)
          || (digits.length > 0 && cpf.includes(digits));
      });
    }

    const sort = this.orderFieldsRetirada.find(o => o.current) || this.orderFieldsRetirada[0];
    const field = sort.field;
    const asc = sort.sortAsc;
    return [...lista].sort((a, b) => {
      const va = this.valorOrdenacaoRetirada(a, field);
      const vb = this.valorOrdenacaoRetirada(b, field);
      let res = 0;
      if (typeof va === 'number' && typeof vb === 'number') {
        res = va - vb;
      } else {
        res = String(va).localeCompare(String(vb), 'pt-BR', { numeric: true, sensitivity: 'base' });
      }
      return asc ? res : -res;
    });
  }

  /** Página atual da grid (desktop tabela + mobile cards). */
  get pedidosRetiradaPage(): Encomenda[] {
    const lista = this.pedidosRetiradaGrid;
    const total = lista.length;
    const maxPage = Math.max(1, Math.ceil(total / this.pageSizeRetirada) || 1);
    const page = Math.min(Math.max(1, this.pageRetirada), maxPage);
    const start = (page - 1) * this.pageSizeRetirada;
    return lista.slice(start, start + this.pageSizeRetirada);
  }

  private syncRetiradaPaginateDummy(): void {
    const total = this.pedidosRetiradaGrid.length;
    if (this.retiradaPaginateDummy.length !== total) {
      this.retiradaPaginateDummy = total > 0 ? Array(total).fill(0) : [];
    }
    const maxPage = Math.max(1, Math.ceil(total / this.pageSizeRetirada) || 1);
    if (this.pageRetirada > maxPage) {
      this.pageRetirada = maxPage;
    }
  }

  private valorOrdenacaoRetirada(item: Encomenda, field: string): string | number {
    switch (field) {
      case 'id':
        return Number(item.id) || 0;
      case 'clienteNome':
        return (item.clienteNome || '').toLowerCase();
      case 'dataRetirada':
        return item.dataRetirada || item.dataEncomenda || '';
      case 'total':
        return Number(item.total) || 0;
      default:
        return (item as any)[field] ?? '';
    }
  }

  arrowRetirada(field: string): string | null {
    const atual = this.orderFieldsRetirada.find(o => o.field === field && o.current);
    return atual ? atual.arrow : null;
  }

  /** Rótulo do escopo atual dos KPIs (alinha com o dropdown de status). */
  get kpiEscopoLabel(): string {
    if (this.filtroStatus === 'EM_OPERACAO') {
      return 'Em operação';
    }
    if (this.filtroStatus) {
      return this.labelStatus(this.filtroStatus);
    }
    return 'Todos os status';
  }

  get kpiEscopoDetalhe(): string {
    const partes = [this.kpiEscopoLabel];
    const nomeCliente = (this.filtroCliente || '').trim();
    if (this.clienteFiltroId != null && nomeCliente) {
      partes.push(nomeCliente);
    }
    return partes.join(' · ');
  }

  carregar(): void {
    this.loading = true;
    this.service.obterTodos().subscribe({
      next: (lista) => {
        this.encomendas = lista || [];
        this.rebuildClientesIndex();
        this.syncRetiradaPaginateDummy();
        this.encomendas.forEach(e => {
          this.statusSelectSnapshot[e.id] = e.status;
          if (e.clienteId) {
            this.carregarFotoCliente(+e.clienteId);
          }
        });
        // Só libera a grid depois de cobrança/entrega das FECHADA —
        // senão o filtro "Em operação" vai removendo linhas conforme cada HTTP chega.
        this.enriquecerFechadasParaFiltro(() => {
          this.loading = false;
          this.tentarAbrirLembreteFechar();
        });
      },
      error: () => {
        this.encomendas = [];
        this.clientesIndex = [];
        this.retiradaPaginateDummy = [];
        this.loading = false;
        this.pushAlert('danger', 'Não foi possível carregar as encomendas.');
      }
    });
  }

  /**
   * Carrega cobrança + entrega de todas as FECHADA e só então chama done.
   * Necessário para o filtro EM_OPERACAO classificar sem flicker.
   */
  private enriquecerFechadasParaFiltro(done: () => void): void {
    const ids = (this.encomendas || [])
      .filter(e => e?.status === 'FECHADA' && e.id != null)
      .map(e => +e.id);
    if (!ids.length) {
      done();
      return;
    }
    let pending = ids.length * 2;
    let finalizado = false;
    const tick = () => {
      pending -= 1;
      if (pending <= 0 && !finalizado) {
        finalizado = true;
        done();
      }
    };
    ids.forEach(id => {
      this.carregarCobranca(id, false, tick);
      this.carregarEntrega(id, false, tick);
    });
  }

  /** Índice único de clientes das encomendas (para autocomplete sem varrer a lista a cada tecla). */
  private rebuildClientesIndex(): void {
    const mapa = new Map<number, { id: number; nome: string; cpf?: string; qtd: number }>();
    (this.encomendas || []).forEach(e => {
      if (!e?.clienteId) {
        return;
      }
      const id = +e.clienteId;
      const atual = mapa.get(id);
      if (atual) {
        atual.qtd += 1;
        return;
      }
      mapa.set(id, {
        id,
        nome: e.clienteNome || `Cliente #${id}`,
        cpf: e.clienteCpf,
        qtd: 1
      });
    });
    this.clientesIndex = Array.from(mapa.values()).sort((a, b) =>
      (a.nome || '').localeCompare(b.nome || '', 'pt-BR')
    );
  }

  fotoCliente(clienteId: number): SafeUrl | null {
    if (clienteId == null) {
      return null;
    }
    return this.fotosCliente[+clienteId] || null;
  }

  inicialCliente(nome: string): string {
    return ((nome || '?').trim().charAt(0) || '?').toUpperCase();
  }

  private carregarFotoCliente(clienteId: number): void {
    if (!clienteId || this.fotosCliente[clienteId] !== undefined || this.fotosClienteLoading.has(clienteId)) {
      return;
    }
    this.fotosClienteLoading.add(clienteId);
    this.clientesService.obterFoto(clienteId).subscribe({
      next: (blob) => {
        this.fotosClienteLoading.delete(clienteId);
        if (!blob || blob.size === 0) {
          this.fotosCliente[clienteId] = null;
          return;
        }
        const objectUrl = URL.createObjectURL(blob);
        this.objectUrls.push(objectUrl);
        this.fotosCliente[clienteId] = this.sanitizer.bypassSecurityTrustUrl(objectUrl);
      },
      error: () => {
        this.fotosClienteLoading.delete(clienteId);
        this.fotosCliente[clienteId] = null;
      }
    });
  }

  podeFecharPedido(item: Encomenda): boolean {
    return !!item?.id
      && item.status !== 'FECHADA'
      && item.status !== 'CANCELADA'
      && item.status !== 'ENTREGUE';
  }

  private tentarAbrirLembreteFechar(): void {
    if (this.modalLembrarFecharAberto || this.modalFecharAberto || this.modalExcluirAberto) {
      return;
    }
    const id = this.lembrarFecharIdPendente;
    if (!id) {
      return;
    }
    const item = (this.encomendas || []).find(e => +e.id === +id);
    if (!item || !this.podeFecharPedido(item)) {
      this.limparQueryLembrarFechar();
      return;
    }
    this.encomendaLembrar = item;
    this.modalLembrarFecharAberto = true;
  }

  confirmarLembreteFechar(): void {
    const item = this.encomendaLembrar;
    this.modalLembrarFecharAberto = false;
    this.encomendaLembrar = null;
    this.limparQueryLembrarFechar();
    if (item) {
      this.abrirModalFechar(item);
    }
  }

  adiarLembreteFechar(): void {
    this.modalLembrarFecharAberto = false;
    this.encomendaLembrar = null;
    this.limparQueryLembrarFechar();
  }

  private limparQueryLembrarFechar(): void {
    this.lembrarFecharIdPendente = null;
    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: { lembrarFechar: null },
      queryParamsHandling: 'merge',
      replaceUrl: true
    });
  }

  limparFiltros(): void {
    this.filtroCliente = '';
    this.clienteFiltroId = null;
    this.listaClientesAberta = false;
    this.filtroStatus = 'EM_OPERACAO';
    this.page = 1;
  }

  verAguardandoRetirada(): void {
    this.painelRetiradaAberto = true;
    this.pageRetirada = 1;
    this.filtroRetirada = '';
    setTimeout(() => {
      const el = document.getElementById('encRetiradaGrid');
      if (el) {
        el.scrollIntoView({ behavior: 'smooth', block: 'start' });
      }
    }, 50);
    const primeiro = this.pedidosAguardandoRetirada[0];
    if (primeiro) {
      this.destacarPedido(primeiro.id);
    }
  }

  togglePainelRetirada(): void {
    this.painelRetiradaAberto = !this.painelRetiradaAberto;
  }

  onFiltroRetiradaChange(): void {
    this.pageRetirada = 1;
    this.syncRetiradaPaginateDummy();
  }

  onPageRetiradaChange(page: number): void {
    this.pageRetirada = page;
  }

  onSortRetirada(column: string): void {
    this.orderFieldsRetirada.forEach(o => o.current = false);
    const field = this.orderFieldsRetirada.find(o => o.field === column);
    if (!field) {
      return;
    }
    field.sortAsc = !field.sortAsc;
    field.current = true;
    field.arrow = field.sortAsc ? this.imgAsc : this.imgDesc;
    this.pageRetirada = 1;
    this.syncRetiradaPaginateDummy();
  }

  onPageChange(page: number): void {
    this.page = page;
  }

  onFiltroStatusChange(): void {
    this.page = 1;
  }

  abrirListaClientes(): void {
    // Autocomplete: não lista tudo no foco; só abre com termo ou dica de digitação.
    this.listaClientesAberta = this.clienteFiltroId == null;
  }

  fecharListaClientes(): void {
    setTimeout(() => this.listaClientesAberta = false, 150);
  }

  onFiltroClienteChange(): void {
    this.clienteFiltroId = null;
    this.listaClientesAberta = true;
    this.page = 1;
  }

  selecionarClienteFiltro(cliente: { id: number; nome: string; cpf?: string }): void {
    if (!cliente?.id) {
      return;
    }
    this.clienteFiltroId = +cliente.id;
    this.filtroCliente = cliente.nome || '';
    this.listaClientesAberta = false;
    this.page = 1;
  }

  limparClienteFiltro(): void {
    this.filtroCliente = '';
    this.clienteFiltroId = null;
    this.listaClientesAberta = false;
    this.page = 1;
  }

  nova(): void {
    this.router.navigate(['/encomenda/form']);
  }

  editar(id: number): void {
    this.router.navigate(['/encomenda/form', id]);
  }

  podeAjustarPedido(item: Encomenda): boolean {
    if (!item?.id) {
      return false;
    }
    const status = item.status;
    return status !== 'FECHADA' && status !== 'ENTREGUE' && status !== 'CANCELADA';
  }

  abrirAjusteRapido(item: Encomenda): void {
    if (!this.podeAjustarPedido(item)) {
      this.pushAlert('danger', 'Pedido fechado, entregue ou cancelado — ajuste rápido indisponível.');
      return;
    }
    this.ajusteEncomendaId = +item.id;
  }

  fecharAjusteRapido(): void {
    this.ajusteEncomendaId = null;
  }

  onAjusteSalvo(_enc?: Encomenda): void {
    this.ajusteEncomendaId = null;
    this.pushAlert('success', 'Pedido ajustado com sucesso.');
    this.carregar();
  }

  abrirModalExcluir(item: Encomenda): void {
    if (!item?.id) {
      return;
    }
    this.encomendaExcluindo = item;
    this.excluindo = false;
    this.modalExcluirAberto = true;
  }

  cancelarModalExcluir(): void {
    if (this.excluindo) {
      return;
    }
    this.modalExcluirAberto = false;
    this.encomendaExcluindo = null;
  }

  confirmarExclusao(): void {
    if (!this.encomendaExcluindo?.id || this.excluindo) {
      return;
    }
    const id = this.encomendaExcluindo.id;
    this.excluindo = true;
    this.service.deletar(id).subscribe({
      next: (res) => {
        this.excluindo = false;
        this.modalExcluirAberto = false;
        this.encomendaExcluindo = null;
        if (this.fluxoId === id) {
          this.fecharFluxo();
        }
        this.pushAlert('success', res?.mensagem || 'Encomenda excluída.');
        this.carregar();
      },
      error: (err) => {
        this.excluindo = false;
        this.pushAlert('danger', err?.error?.message || 'Erro ao excluir.');
      }
    });
  }

  podeCancelarPedido(item: Encomenda): boolean {
    if (!item?.id) {
      return false;
    }
    const status = item.status;
    if (status === 'CANCELADA' || status === 'ENTREGUE') {
      return false;
    }
    const entrega = this.entregas[item.id];
    if (entrega?.status === 'RETIRADA' || entrega?.status === 'ENTREGUE') {
      return false;
    }
    return true;
  }

  abrirModalCancelar(item: Encomenda): void {
    if (!this.podeCancelarPedido(item)) {
      this.pushAlert('danger', 'Este pedido não pode ser cancelado.');
      return;
    }
    this.encomendaCancelando = item;
    this.motivoCancelamento = '';
    this.cancelando = false;
    this.modalCancelarAberto = true;
    if (item?.id != null && this.cobrancas[item.id] === undefined) {
      this.carregarCobranca(item.id, false);
    }
  }

  fecharModalCancelar(): void {
    if (this.cancelando) {
      return;
    }
    this.modalCancelarAberto = false;
    this.encomendaCancelando = null;
    this.motivoCancelamento = '';
  }

  textoConfirmacaoCancelamento(): string {
    if (!this.encomendaCancelando?.id) {
      return 'Cancelar este pedido?';
    }
    if (this.isCobrancaPaga(this.encomendaCancelando.id)) {
      return 'Cancelar o pedido e estornar o pagamento?';
    }
    if (this.cobrancas[this.encomendaCancelando.id]) {
      return 'Cancelar o pedido e a cobrança pendente?';
    }
    return 'Cancelar este pedido?';
  }

  confirmarCancelamento(): void {
    if (!this.encomendaCancelando?.id || this.cancelando) {
      return;
    }
    const id = this.encomendaCancelando.id;
    this.cancelando = true;
    this.service.cancelar(id, this.motivoCancelamento?.trim() || undefined).subscribe({
      next: (res) => {
        this.cancelando = false;
        this.modalCancelarAberto = false;
        this.encomendaCancelando = null;
        this.motivoCancelamento = '';
        if (this.fluxoId === id) {
          this.fecharFluxo();
        }
        delete this.cobrancas[id];
        delete this.entregas[id];
        this.pushAlert('success', res?.mensagem || 'Encomenda cancelada.');
        this.carregar();
      },
      error: (err) => {
        this.cancelando = false;
        this.pushAlert('danger', err?.error?.message || 'Erro ao cancelar a encomenda.');
      }
    });
  }

  trocarStatus(item: Encomenda, status: StatusEncomenda): void {
    if (!item?.id || item.status === status) {
      return;
    }
    if (status === 'FECHADA') {
      this.abrirModalFechar(item);
      return;
    }
    this.service.atualizarStatus(item.id, status).subscribe({
      next: (res) => {
        item.status = res.status;
        this.statusSelectSnapshot[item.id] = res.status;
        this.pushAlert('success', res?.infoResponseDTO?.mensagem || 'Status atualizado.');
      },
      error: (err) => {
        this.statusSelectSnapshot[item.id] = item.status;
        this.pushAlert('danger', err?.error?.message || 'Erro ao atualizar status.');
      }
    });
  }

  abrirModalFechar(item: Encomenda): void {
    this.encomendaFechando = item;
    this.tipoEntregaEscolhido = 'RETIRADA_LOJA';
    this.modalFecharAberto = true;
    this.statusSelectSnapshot[item.id] = item.status;
  }

  cancelarModalFechar(): void {
    if (this.encomendaFechando?.id != null) {
      this.statusSelectSnapshot[this.encomendaFechando.id] = this.encomendaFechando.status;
    }
    this.modalFecharAberto = false;
    this.encomendaFechando = null;
    this.fechando = false;
  }

  confirmarFechamento(): void {
    if (!this.encomendaFechando?.id || !this.tipoEntregaEscolhido || this.fechando) {
      return;
    }
    const item = this.encomendaFechando;
    if (this.tipoEntregaEscolhido === 'ENTREGA_ENDERECO') {
      this.validarEnderecoAntesDeFechar(item);
      return;
    }
    this.executarFechamento(item);
  }

  fecharModalEndereco(): void {
    this.modalEnderecoAberto = false;
  }

  irCorrigirCliente(clienteId: number): void {
    this.modalEnderecoAberto = false;
    this.cancelarModalFechar();
    if (clienteId) {
      this.router.navigate(['/clientes/form', clienteId]);
    }
  }

  private validarEnderecoAntesDeFechar(item: Encomenda): void {
    const clienteId = item?.clienteId;
    if (!clienteId) {
      this.pushAlert('danger', 'Encomenda sem cliente associado.');
      return;
    }
    this.fechando = true;
    this.clientesService.getClienteById(+clienteId).subscribe({
      next: (cliente) => {
        this.enderecoValidacao.validarParaEntrega(cliente).subscribe(resultado => {
          if (!resultado.valido) {
            this.fechando = false;
            this.clienteEnderecoId = +clienteId;
            this.clienteEnderecoNome = cliente?.nome || item.clienteNome;
            this.problemasEndereco = resultado.problemas || [];
            this.modalEnderecoAberto = true;
            return;
          }
          this.executarFechamento(item);
        });
      },
      error: () => {
        this.fechando = false;
        this.pushAlert('danger', 'Não foi possível validar o endereço do cliente.');
      }
    });
  }

  private executarFechamento(item: Encomenda): void {
    this.fechando = true;
    this.entregaService.fecharEncomenda(item.id, this.tipoEntregaEscolhido).subscribe({
      next: (entrega) => {
        item.status = 'FECHADA';
        this.statusSelectSnapshot[item.id] = 'FECHADA';
        this.entregas[item.id] = entrega;
        this.modalFecharAberto = false;
        this.encomendaFechando = null;
        this.fechando = false;
        const msg = entrega?.infoResponseDTO?.mensagem
          || 'Encomenda fechada com entrega definida. Cobrança gerada.';
        this.pushAlert('success', msg);
        this.abrirFluxo(item, this.isCobrancaPaga(item.id) ? 'entrega' : 'pagamento');
      },
      error: (err) => {
        this.fechando = false;
        this.statusSelectSnapshot[item.id] = item.status;
        this.pushAlert('danger', err?.error?.message || 'Erro ao fechar encomenda.');
      }
    });
  }

  isCobrancaPaga(encomendaId: number): boolean {
    return this.cobrancas[encomendaId]?.status === 'PAGA';
  }

  /** FECHADA com cobrança já carregada e ainda não paga. */
  pagamentoPendente(item: Encomenda): boolean {
    if (!item?.id || item.status !== 'FECHADA') {
      return false;
    }
    const id = +item.id;
    if (!Object.prototype.hasOwnProperty.call(this.cobrancas, id)) {
      return false;
    }
    return !this.isCobrancaPaga(id);
  }

  get fluxoItem(): Encomenda {
    if (this.fluxoId == null) {
      return null;
    }
    return this.encomendas.find(e => +e.id === +this.fluxoId) || null;
  }

  get fluxoAberto(): boolean {
    return this.fluxoId != null;
  }

  abrirFluxo(item: Encomenda, aba: 'resumo' | 'pagamento' | 'entrega' = 'resumo'): void {
    if (!item?.id) {
      return;
    }
    this.fluxoId = +item.id;
    this.fluxoAba = aba;
    this.painelAbertoId = +item.id;
    this.painelEntregaId = +item.id;
    this.carregarCobranca(item.id, true);
    this.carregarEntrega(item.id, true);
    this.iniciarRastreioPolling(item.id);
    this.iniciarMotoAnim();
  }

  fecharFluxo(): void {
    const idAnterior = this.fluxoId;
    const aguardavaRetirada = idAnterior != null && this.aguardandoRetiradaLoja(idAnterior);
    this.fluxoId = null;
    this.fluxoAba = 'resumo';
    this.painelAbertoId = null;
    this.painelEntregaId = null;
    this.posPagamentoHighlight = false;
    this.entregaRevealAnim = false;
    this.parceiroModal = null;
    if (idAnterior != null) {
      this.entregaErro[idAnterior] = null;
    }
    this.limparPosPagamentoTimer();
    this.pararRastreioPolling();
    this.pararMotoAnim();

    // Mantém o pedido na grid de balcão (não “some” ao fechar o modal).
    if (aguardavaRetirada) {
      this.painelRetiradaAberto = true;
      this.pageRetirada = 1;
      this.destacarPedido(idAnterior);
      setTimeout(() => {
        const el = document.getElementById('encRetiradaGrid');
        if (el) {
          el.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
        }
      }, 50);
    }
  }

  private destacarPedido(id: number): void {
    this.limparDestaquePedido();
    this.destaquePedidoId = +id;
    this.destaquePedidoTimer = setTimeout(() => {
      this.destaquePedidoId = null;
      this.destaquePedidoTimer = null;
    }, 6000);
  }

  private limparDestaquePedido(): void {
    if (this.destaquePedidoTimer) {
      clearTimeout(this.destaquePedidoTimer);
      this.destaquePedidoTimer = null;
    }
    this.destaquePedidoId = null;
  }

  selecionarFluxoAba(aba: 'resumo' | 'pagamento' | 'entrega'): void {
    this.fluxoAba = aba;
    if (aba !== 'entrega') {
      this.entregaRevealAnim = false;
      return;
    }
    if (this.fluxoId != null) {
      this.carregarEntrega(this.fluxoId, true);
    }
  }

  /** Retry manual na aba Entrega. */
  recarregarEntregaFluxo(): void {
    if (this.fluxoId == null) {
      return;
    }
    this.carregarEntrega(this.fluxoId, true);
  }

  perfilParceiro(entrega: Entrega): ParceiroEntregaPerfil {
    return perfilParceiroPorNome(entrega?.parceiroNome);
  }

  abrirParceiroModal(entrega: Entrega, event?: Event): void {
    if (event) {
      event.stopPropagation();
      event.preventDefault();
    }
    if (!entrega || entrega.tipo !== 'ENTREGA_ENDERECO') {
      return;
    }
    this.parceiroModal = this.perfilParceiro(entrega);
  }

  fecharParceiroModal(): void {
    this.parceiroModal = null;
  }

  onRowClick(item: Encomenda): void {
    if (!item?.id || item.status !== 'FECHADA') {
      return;
    }
    this.abrirFluxo(item, this.isCobrancaPaga(item.id) ? 'entrega' : 'pagamento');
  }

  togglePagamento(item: Encomenda): void {
    if (!item?.id) {
      return;
    }
    if (this.fluxoId === +item.id && this.fluxoAba === 'pagamento') {
      this.fecharFluxo();
      return;
    }
    this.abrirFluxo(item, 'pagamento');
  }

  toggleEntrega(item: Encomenda): void {
    if (!item?.id) {
      return;
    }
    if (this.fluxoId === +item.id && this.fluxoAba === 'entrega') {
      this.fecharFluxo();
      return;
    }
    this.abrirFluxo(item, 'entrega');
  }

  @HostListener('document:keydown.escape')
  onEscapeFluxo(): void {
    if (this.modalEnderecoAberto) {
      this.fecharModalEndereco();
      return;
    }
    if (this.parceiroModal) {
      this.fecharParceiroModal();
      return;
    }
    if (this.modalExcluirAberto || this.modalFecharAberto || this.modalLembrarFecharAberto) {
      if (this.modalLembrarFecharAberto) {
        this.adiarLembreteFechar();
      }
      return;
    }
    if (this.fluxoAberto) {
      this.fecharFluxo();
    }
  }

  avancarRastreio(encomendaId: number): void {
    const entrega = this.entregas[encomendaId];
    if (!entrega?.id) {
      return;
    }
    if (!this.isCobrancaPaga(encomendaId)) {
      const msg = entrega.tipo === 'RETIRADA_LOJA'
        ? 'Pagamento pendente — confirme a cobrança antes de confirmar a retirada.'
        : 'Pagamento pendente — confirme a cobrança antes de avançar a entrega.';
      this.pushAlert('danger', msg);
      const item = (this.encomendas || []).find(e => +e.id === +encomendaId);
      if (item) {
        this.abrirFluxo(item, 'pagamento');
      }
      return;
    }
    const eraRetiradaLoja = entrega.tipo === 'RETIRADA_LOJA'
      && entrega.status === 'AGUARDANDO_RETIRADA';
    this.entregaService.avancarRastreio(entrega.id).subscribe({
      next: (atualizada) => {
        this.aplicarEntrega(encomendaId, atualizada);
        if (eraRetiradaLoja && (atualizada?.status === 'RETIRADA' || atualizada?.status === 'ENTREGUE')) {
          this.marcarEncomendaLocalEntregue(encomendaId);
          this.pushAlert('success', `Retirada do pedido #${encomendaId} confirmada.`);
          if (this.fluxoId === +encomendaId) {
            this.fecharFluxoSilencioso();
          }
        }
      },
      error: (err) => this.pushAlert('danger', err?.error?.message || 'Erro ao avançar rastreio.')
    });
  }

  /** Atualiza status local após backend concluir retirada/entrega. */
  private marcarEncomendaLocalEntregue(encomendaId: number): void {
    const item = (this.encomendas || []).find(e => +e.id === +encomendaId);
    if (!item) {
      return;
    }
    item.status = 'ENTREGUE';
    this.statusSelectSnapshot[encomendaId] = 'ENTREGUE';
  }

  /** Fecha o modal sem o alerta de “ainda aguardando retirada”. */
  private fecharFluxoSilencioso(): void {
    const idAnterior = this.fluxoId;
    this.fluxoId = null;
    this.fluxoAba = 'resumo';
    this.painelAbertoId = null;
    this.painelEntregaId = null;
    this.posPagamentoHighlight = false;
    this.entregaRevealAnim = false;
    this.parceiroModal = null;
    if (idAnterior != null) {
      this.entregaErro[idAnterior] = null;
    }
    this.limparPosPagamentoTimer();
    this.pararRastreioPolling();
    this.pararMotoAnim();
  }

  pagar(encomendaId: number, meio: MeioPagamento): void {
    const cobranca = this.cobrancas[encomendaId];
    if (!cobranca?.id) {
      return;
    }
    this.cobrancaService.confirmarPagamento(cobranca.id, meio).subscribe({
      next: (pago) => {
        this.cobrancas[encomendaId] = pago;
        this.pushAlert('success',
          `Pagamento confirmado via ${meio === 'PIX' ? 'PIX' : 'boleto'}. Abrindo entrega…`);
        this.iniciarTransicaoPosPagamento(encomendaId);
      },
      error: (err) => this.pushAlert('danger', err?.error?.message || 'Erro ao confirmar pagamento.')
    });
  }

  /** Destaca o pagamento e muda com suavidade para a aba Entrega. */
  private iniciarTransicaoPosPagamento(encomendaId: number): void {
    if (this.fluxoId !== +encomendaId) {
      const item = (this.encomendas || []).find(e => +e.id === +encomendaId);
      if (item) {
        this.abrirFluxo(item, 'pagamento');
      }
    }
    this.limparPosPagamentoTimer();
    this.posPagamentoHighlight = true;
    this.entregaRevealAnim = false;
    this.posPagamentoTimer = setTimeout(() => {
      this.fluxoAba = 'entrega';
      this.posPagamentoHighlight = false;
      this.entregaRevealAnim = true;
      this.carregarEntrega(encomendaId, true);
      this.iniciarRastreioPolling(encomendaId);
      this.iniciarMotoAnim();
      this.posPagamentoTimer = setTimeout(() => {
        this.entregaRevealAnim = false;
        this.posPagamentoTimer = null;
      }, 1200);
    }, 850);
  }

  private limparPosPagamentoTimer(): void {
    if (this.posPagamentoTimer) {
      clearTimeout(this.posPagamentoTimer);
      this.posPagamentoTimer = null;
    }
  }

  baixarBoleto(cobranca: Cobranca): void {
    this.baixarPdfCobranca(cobranca, 'boleto', `boleto-${cobranca?.id}.pdf`, 'Não foi possível baixar o boleto.');
  }

  baixarRecibo(cobranca: Cobranca): void {
    this.baixarPdfCobranca(cobranca, 'recibo', `recibo-${cobranca?.id}.pdf`, 'Não foi possível baixar o recibo.');
  }

  baixarNotaFiscal(cobranca: Cobranca): void {
    this.baixarPdfCobranca(cobranca, 'nota-fiscal', `nota-fiscal-${cobranca?.id}.pdf`,
      'Não foi possível baixar a nota fiscal.');
  }

  private baixarPdfCobranca(
    cobranca: Cobranca,
    tipo: 'boleto' | 'recibo' | 'nota-fiscal',
    nomeArquivo: string,
    msgErro: string
  ): void {
    if (!cobranca?.id) {
      return;
    }
    const req = tipo === 'boleto'
      ? this.cobrancaService.boletoPdf(cobranca.id, true)
      : tipo === 'recibo'
        ? this.cobrancaService.reciboPdf(cobranca.id, true)
        : this.cobrancaService.notaFiscalPdf(cobranca.id, true);
    req.subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        this.objectUrls.push(url);
        const a = document.createElement('a');
        a.href = url;
        a.download = nomeArquivo;
        a.click();
      },
      error: () => this.pushAlert('danger', msgErro)
    });
  }

  copiar(texto: string, rotulo: string): void {
    if (!texto || !navigator?.clipboard) {
      this.pushAlert('danger', 'Não foi possível copiar.');
      return;
    }
    navigator.clipboard.writeText(texto).then(
      () => this.pushAlert('success', `${rotulo} copiado.`),
      () => this.pushAlert('danger', 'Não foi possível copiar.')
    );
  }

  labelStatus(status: string): string {
    return labelStatusEncomenda(status);
  }

  labelCobranca(status: string): string {
    return labelStatusCobranca(status);
  }

  labelTipo(tipo: string): string {
    return labelTipoEntrega(tipo);
  }

  /** dataRetirada = agenda do cliente; o rótulo depende do tipo de entrega. */
  labelDataAgenda(item: Encomenda): string {
    const ent = item?.id != null ? this.entregas[+item.id] : null;
    if (ent?.tipo === 'ENTREGA_ENDERECO') {
      return 'Entrega prevista';
    }
    if (ent?.tipo === 'RETIRADA_LOJA') {
      return 'Retirada prevista';
    }
    return 'Prevista';
  }

  labelEntrega(status: string): string {
    return labelStatusEntrega(status);
  }

  statusClass(status: string): string {
    switch (status) {
      case 'ABERTA': return 'is-aberta';
      case 'CONFIRMADA': return 'is-confirmada';
      case 'EM_PRODUCAO': return 'is-producao';
      case 'PRONTA': return 'is-pronta';
      case 'ENTREGUE': return 'is-entregue';
      case 'FECHADA': return 'is-fechada';
      case 'CANCELADA': return 'is-cancelada';
      default: return '';
    }
  }

  formatPreco(value: number): string {
    if (value == null) {
      return '—';
    }
    return Number(value).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
  }

  formatData(value: string): string {
    if (!value) {
      return '—';
    }
    const d = new Date(value);
    if (!Number.isFinite(d.getTime())) {
      return value;
    }
    return d.toLocaleString('pt-BR');
  }

  formatDataCurta(value: string): string {
    if (!value) {
      return '—';
    }
    if (/^\d{4}-\d{2}-\d{2}$/.test(value)) {
      const [y, m, d] = value.split('-');
      return `${d}/${m}/${y}`;
    }
    return this.formatData(value);
  }

  mapBounds(entrega: Entrega): { minLat: number; maxLat: number; minLng: number; maxLng: number } {
    const disp = entrega?.id != null ? this.motoDisplay[entrega.id] : null;
    const atualLat = disp?.lat != null ? disp.lat : entrega?.atualLat;
    const atualLng = disp?.lng != null ? disp.lng : entrega?.atualLng;
    const lats = [entrega.lojaLat, entrega.destinoLat, atualLat].filter(v => v != null).map(Number);
    const lngs = [entrega.lojaLng, entrega.destinoLng, atualLng].filter(v => v != null).map(Number);
    const pad = this.zoomPad(entrega);
    return {
      minLat: Math.min(...lats) - pad,
      maxLat: Math.max(...lats) + pad,
      minLng: Math.min(...lngs) - pad,
      maxLng: Math.max(...lngs) + pad
    };
  }

  /** Padding menor = mais zoom na moto. */
  zoomPad(entrega: Entrega): number {
    if (!entrega || entrega.status === 'ENTREGUE' || entrega.status === 'AGUARDANDO_PARCEIRO') {
      return 0.006;
    }
    if (entrega.status === 'NO_LOCAL') {
      return 0.0035;
    }
    return 0.004;
  }

  mapViewBox(entrega: Entrega): string {
    const moto = this.motoPoint(entrega);
    const prog = Number(entrega?.progressoRota || 0);
    // Zoom segue a moto: viewBox menor centrado nela
    let size = 100;
    if (this.entregaEmAndamento(entrega?.status)) {
      size = Math.max(42, 100 - prog * 0.35);
    } else if (entrega?.status === 'ENTREGUE') {
      size = 70;
    }
    const half = size / 2;
    let x = moto.x - half;
    let y = moto.y - half;
    x = Math.max(0, Math.min(100 - size, x));
    y = Math.max(0, Math.min(100 - size, y));
    return `${x.toFixed(2)} ${y.toFixed(2)} ${size.toFixed(2)} ${size.toFixed(2)}`;
  }

  mapPoint(lat: number, lng: number, entrega: Entrega): { x: number; y: number } {
    if (!entrega || lat == null || lng == null) {
      return { x: 50, y: 50 };
    }
    const b = this.mapBounds(entrega);
    const x = ((Number(lng) - b.minLng) / (b.maxLng - b.minLng || 1)) * 100;
    const y = (1 - (Number(lat) - b.minLat) / (b.maxLat - b.minLat || 1)) * 100;
    return {
      x: Math.max(4, Math.min(96, x)),
      y: Math.max(6, Math.min(94, y))
    };
  }

  motoPoint(entrega: Entrega): { x: number; y: number } {
    if (!entrega) {
      return { x: 50, y: 50 };
    }
    const disp = entrega.id != null ? this.motoDisplay[entrega.id] : null;
    const lat = disp?.lat != null ? disp.lat : Number(entrega.atualLat);
    const lng = disp?.lng != null ? disp.lng : Number(entrega.atualLng);
    return this.mapPoint(lat, lng, entrega);
  }

  rotaPath(entrega: Entrega): string {
    if (!entrega?.lojaLat || !entrega?.destinoLat) {
      return '';
    }
    const a = this.mapPoint(entrega.lojaLat, entrega.lojaLng, entrega);
    const b = this.mapPoint(entrega.destinoLat, entrega.destinoLng, entrega);
    const mx = (a.x + b.x) / 2;
    const my = Math.min(a.y, b.y) - 10;
    return `M ${a.x} ${a.y} Q ${mx} ${my} ${b.x} ${b.y}`;
  }

  motoRotation(entrega: Entrega): number {
    if (!entrega?.lojaLat || !entrega?.destinoLat) {
      return 0;
    }
    const a = this.motoPoint(entrega);
    let b: { x: number; y: number };
    if (entrega.status === 'A_CAMINHO_LOJA' || entrega.status === 'AGUARDANDO_PARCEIRO') {
      b = this.mapPoint(entrega.lojaLat, entrega.lojaLng, entrega);
    } else {
      b = this.mapPoint(entrega.destinoLat, entrega.destinoLng, entrega);
    }
    return Math.atan2(b.y - a.y, b.x - a.x) * (180 / Math.PI);
  }

  entregaEmAndamento(status: StatusEntrega | string): boolean {
    return status === 'AGUARDANDO_PARCEIRO'
      || status === 'A_CAMINHO_LOJA'
      || status === 'NO_LOCAL'
      || status === 'A_CAMINHO_CLIENTE';
  }

  timelineState(stepStatus: StatusEntrega, atual: StatusEntrega | string): 'done' | 'current' | 'todo' {
    const ordem = this.timelineIfood.map(s => s.status);
    const iStep = ordem.indexOf(stepStatus);
    const iAtual = ordem.indexOf(atual as StatusEntrega);
    if (iAtual < 0) {
      return 'todo';
    }
    if (iStep < iAtual) {
      return 'done';
    }
    if (iStep === iAtual) {
      return 'current';
    }
    return 'todo';
  }

  formatEta(minutos: number): string {
    if (minutos == null) {
      return '—';
    }
    if (minutos <= 0) {
      return 'Chegou';
    }
    if (minutos === 1) {
      return '1 min';
    }
    return `${minutos} min`;
  }

  private aplicarEntrega(encomendaId: number, entrega: Entrega): void {
    const anterior = this.entregas[encomendaId];
    this.entregas[encomendaId] = entrega;
    this.syncRetiradaPaginateDummy();
    if (entrega?.atualLat == null || entrega?.atualLng == null) {
      return;
    }
    const cur = this.motoDisplay[encomendaId];
    const alvoLat = Number(entrega.atualLat);
    const alvoLng = Number(entrega.atualLng);
    // Se o backend recalibrou o endereço (ex.: CEP DF), reseta a moto no mapa.
    const destinoMudou = anterior
      && anterior.destinoLat != null
      && entrega.destinoLat != null
      && (Math.abs(Number(anterior.destinoLat) - Number(entrega.destinoLat)) > 0.01
        || Math.abs(Number(anterior.destinoLng) - Number(entrega.destinoLng)) > 0.01);
    if (!cur || destinoMudou) {
      this.motoDisplay[encomendaId] = { lat: alvoLat, lng: alvoLng };
    }
  }

  private carregarCobranca(encomendaId: number, abrirPainel: boolean, onDone?: () => void): void {
    if (!encomendaId) {
      if (onDone) {
        onDone();
      }
      return;
    }
    this.cobrancaLoading[encomendaId] = true;
    this.cobrancaService.obterPorEncomenda(encomendaId).subscribe({
      next: (cobranca) => {
        this.cobrancas[encomendaId] = cobranca;
        this.cobrancaLoading[encomendaId] = false;
        if (abrirPainel) {
          this.painelAbertoId = encomendaId;
        }
        this.carregarImagensCobranca(cobranca);
        if (onDone) {
          onDone();
        }
      },
      error: () => {
        this.cobrancas[encomendaId] = null;
        this.cobrancaLoading[encomendaId] = false;
        if (abrirPainel) {
          this.pushAlert('danger', 'Cobrança ainda não encontrada para esta encomenda.');
        }
        if (onDone) {
          onDone();
        }
      }
    });
  }

  private carregarEntrega(encomendaId: number, abrirPainel: boolean, onDone?: () => void): void {
    const id = +encomendaId;
    if (!id) {
      if (onDone) {
        onDone();
      }
      return;
    }
    const seq = (this.entregaRequestSeq[id] || 0) + 1;
    this.entregaRequestSeq[id] = seq;
    this.entregaLoading[id] = true;
    this.entregaErro[id] = null;
    this.entregaService.obterPorEncomenda(id).subscribe({
      next: (entrega) => {
        if (this.entregaRequestSeq[id] !== seq) {
          if (onDone) {
            onDone();
          }
          return;
        }
        this.aplicarEntrega(id, entrega);
        this.entregaErro[id] = null;
        this.entregaLoading[id] = false;
        if (abrirPainel) {
          this.painelEntregaId = id;
        }
        if (entrega?.tipo === 'ENTREGA_ENDERECO'
            && this.entregaEmAndamento(entrega.status)
            && this.isCobrancaPaga(id)) {
          this.iniciarRastreioPolling(id);
          this.iniciarMotoAnim();
        }
        if (onDone) {
          onDone();
        }
      },
      error: (err: HttpErrorResponse) => {
        if (this.entregaRequestSeq[id] !== seq) {
          if (onDone) {
            onDone();
          }
          return;
        }
        this.entregas[id] = null;
        this.entregaLoading[id] = false;
        this.entregaErro[id] = this.mensagemErroEntrega(err);
        if (onDone) {
          onDone();
        }
      }
    });
  }

  private mensagemErroEntrega(err: HttpErrorResponse): string {
    const status = err?.status;
    if (status === 401 || status === 403) {
      return 'Sessão expirada ou sem permissão para carregar a entrega. Faça login novamente ou tente de novo.';
    }
    if (status === 0) {
      return 'Não foi possível conectar à API. Verifique se o backend está no ar e tente novamente.';
    }
    if (status === 404) {
      return 'Entrega não encontrada para esta encomenda.';
    }
    if (status >= 500) {
      return 'Erro no servidor ao carregar a entrega. Tente novamente em instantes.';
    }
    return 'Não foi possível carregar a entrega. Tente novamente.';
  }

  private iniciarRastreioPolling(encomendaId: number): void {
    this.pararRastreioPolling();
    this.agendarProximoPoll(encomendaId);
  }

  /** Poll com intervalo irregular (≈1.7s–4.3s) para não parecer relógio fixo. */
  private agendarProximoPoll(encomendaId: number): void {
    const delay = 1700 + Math.floor(Math.random() * 2600);
    this.rastreioTimer = setTimeout(() => {
      this.rastreioTimer = null;
      const entrega = this.entregas[encomendaId];
      if (!entrega || entrega.tipo !== 'ENTREGA_ENDERECO' || !this.entregaEmAndamento(entrega.status)) {
        return;
      }
      if (!this.isCobrancaPaga(encomendaId)) {
        return;
      }
      if (this.painelEntregaId !== encomendaId && this.fluxoId !== encomendaId) {
        return;
      }
      this.entregaService.obterPorEncomenda(encomendaId).subscribe({
        next: (atualizada) => {
          this.aplicarEntrega(encomendaId, atualizada);
          if (this.entregaEmAndamento(atualizada.status)
              && (this.painelEntregaId === encomendaId || this.fluxoId === encomendaId)) {
            this.agendarProximoPoll(encomendaId);
          }
        },
        error: () => {
          if (this.painelEntregaId === encomendaId || this.fluxoId === encomendaId) {
            this.agendarProximoPoll(encomendaId);
          }
        }
      });
    }, delay);
  }

  private pararRastreioPolling(): void {
    if (this.rastreioTimer) {
      clearTimeout(this.rastreioTimer);
      this.rastreioTimer = null;
    }
  }

  private iniciarMotoAnim(): void {
    this.pararMotoAnim();
    this.motoAnimTimer = setInterval(() => {
      const id = this.painelEntregaId != null ? this.painelEntregaId : this.fluxoId;
      if (id == null) {
        return;
      }
      const alvo = this.entregas[id];
      if (!alvo || alvo.atualLat == null || alvo.atualLng == null) {
        return;
      }
      const cur = this.motoDisplay[id] || { lat: Number(alvo.atualLat), lng: Number(alvo.atualLng) };
      const tLat = Number(alvo.atualLat);
      const tLng = Number(alvo.atualLng);
      // Fator variável: às vezes a moto “acelera”, às vezes “freia”
      const factor = 0.10 + Math.random() * 0.18;
      this.motoDisplay[id] = {
        lat: cur.lat + (tLat - cur.lat) * factor,
        lng: cur.lng + (tLng - cur.lng) * factor
      };
    }, 50);
  }

  private pararMotoAnim(): void {
    if (this.motoAnimTimer) {
      clearInterval(this.motoAnimTimer);
      this.motoAnimTimer = null;
    }
  }

  private carregarImagensCobranca(cobranca: Cobranca): void {
    if (!cobranca?.id) {
      return;
    }
    if (this.pixQr[cobranca.id] === undefined) {
      this.cobrancaService.pixQrPng(cobranca.id).subscribe({
        next: (blob) => this.pixQr[cobranca.id] = this.toSafeUrl(blob),
        error: () => this.pixQr[cobranca.id] = null
      });
    }
    if (this.boletoBarcode[cobranca.id] === undefined) {
      this.cobrancaService.boletoBarcodePng(cobranca.id).subscribe({
        next: (blob) => this.boletoBarcode[cobranca.id] = this.toSafeUrl(blob),
        error: () => this.boletoBarcode[cobranca.id] = null
      });
    }
  }

  private toSafeUrl(blob: Blob): SafeUrl | null {
    if (!blob || blob.size === 0) {
      return null;
    }
    const objectUrl = URL.createObjectURL(blob);
    this.objectUrls.push(objectUrl);
    return this.sanitizer.bypassSecurityTrustUrl(objectUrl);
  }

  private pushAlert(type: string, msg: string): void {
    this.listAlerts = [{ type, msg, timeout: this.TimeOut }];
  }
}
