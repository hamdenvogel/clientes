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
import { Constants } from 'src/app/shared/constants';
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
  filtroStatus: StatusEncomenda | '' = '';
  readonly TimeOut = Constants.TIMEOUT;
  readonly statusOpcoes = STATUS_ENCOMENDA_OPCOES;
  readonly tipoEntregaOpcoes = TIPO_ENTREGA_OPCOES;
  readonly timelineIfood = TIMELINE_ENTREGA_IFOOD;
  readonly maxSugestoesCliente = 12;

  cobrancas: { [encomendaId: number]: Cobranca | null } = {};
  cobrancaLoading: { [encomendaId: number]: boolean } = {};
  entregas: { [encomendaId: number]: Entrega | null } = {};
  entregaLoading: { [encomendaId: number]: boolean } = {};
  /** Posição animada da moto (lerp suave até o ponto do backend). */
  motoDisplay: { [encomendaId: number]: { lat: number; lng: number } } = {};
  painelAbertoId: number = null;
  painelEntregaId: number = null;
  /** Modal centralizado do fluxo (resumo / pagamento / entrega). */
  fluxoId: number = null;
  fluxoAba: 'resumo' | 'pagamento' | 'entrega' = 'resumo';
  pixQr: { [cobrancaId: number]: SafeUrl | null } = {};
  boletoBarcode: { [cobrancaId: number]: SafeUrl | null } = {};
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

  /** Lembrete pós-criação: "Pode fechar o pedido?" */
  modalLembrarFecharAberto = false;
  encomendaLembrar: Encomenda = null;
  private lembrarFecharIdPendente: number = null;

  constructor(
    private service: EncomendaService,
    private cobrancaService: CobrancaService,
    private entregaService: EntregaService,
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
  }

  get clientesSugestoes(): Array<{ id: number; nome: string; cpf?: string; qtd: number }> {
    const mapa = new Map<number, { id: number; nome: string; cpf?: string; qtd: number }>();
    (this.encomendas || []).forEach(e => {
      if (!e?.clienteId) {
        return;
      }
      const atual = mapa.get(+e.clienteId);
      if (atual) {
        atual.qtd += 1;
        return;
      }
      mapa.set(+e.clienteId, {
        id: +e.clienteId,
        nome: e.clienteNome || `Cliente #${e.clienteId}`,
        cpf: e.clienteCpf,
        qtd: 1
      });
    });

    const termo = (this.filtroCliente || '').trim().toLowerCase();
    const digits = termo.replace(/\D/g, '');
    let lista = Array.from(mapa.values()).sort((a, b) =>
      (a.nome || '').localeCompare(b.nome || '', 'pt-BR')
    );

    if (termo) {
      lista = lista.filter(c => {
        const nome = (c.nome || '').toLowerCase();
        const cpf = (c.cpf || '').replace(/\D/g, '');
        return nome.includes(termo) || (digits.length > 0 && cpf.includes(digits));
      });
    }

    return lista.slice(0, this.maxSugestoesCliente);
  }

  get filtradas(): Encomenda[] {
    const termo = (this.filtroCliente || '').trim().toLowerCase();
    const digits = termo.replace(/\D/g, '');
    return (this.encomendas || []).filter(item => {
      if (this.filtroStatus && item.status !== this.filtroStatus) {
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

  get totalGeral(): number {
    return (this.encomendas || []).reduce((acc, e) => acc + Number(e.total || 0), 0);
  }

  get emAndamento(): number {
    return (this.encomendas || []).filter(e =>
      e.status !== 'ENTREGUE' && e.status !== 'CANCELADA' && e.status !== 'FECHADA'
    ).length;
  }

  carregar(): void {
    this.loading = true;
    this.service.obterTodos().subscribe({
      next: (lista) => {
        this.encomendas = lista || [];
        this.loading = false;
        this.encomendas.forEach(e => {
          this.statusSelectSnapshot[e.id] = e.status;
          if (e.status === 'FECHADA') {
            this.carregarCobranca(e.id, false);
            this.carregarEntrega(e.id, false);
          }
        });
        this.tentarAbrirLembreteFechar();
      },
      error: () => {
        this.encomendas = [];
        this.loading = false;
        this.pushAlert('danger', 'Não foi possível carregar as encomendas.');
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
    this.filtroStatus = '';
  }

  abrirListaClientes(): void {
    this.listaClientesAberta = true;
  }

  fecharListaClientes(): void {
    setTimeout(() => this.listaClientesAberta = false, 150);
  }

  onFiltroClienteChange(): void {
    this.clienteFiltroId = null;
    this.listaClientesAberta = true;
  }

  selecionarClienteFiltro(cliente: { id: number; nome: string; cpf?: string }): void {
    if (!cliente?.id) {
      return;
    }
    this.clienteFiltroId = +cliente.id;
    this.filtroCliente = cliente.nome || '';
    this.listaClientesAberta = false;
  }

  limparClienteFiltro(): void {
    this.filtroCliente = '';
    this.clienteFiltroId = null;
    this.listaClientesAberta = false;
  }

  nova(): void {
    this.router.navigate(['/encomenda/form']);
  }

  editar(id: number): void {
    this.router.navigate(['/encomenda/form', id]);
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
    this.fechando = true;
    const item = this.encomendaFechando;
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
    this.fluxoId = null;
    this.fluxoAba = 'resumo';
    this.painelAbertoId = null;
    this.painelEntregaId = null;
    this.pararRastreioPolling();
    this.pararMotoAnim();
  }

  selecionarFluxoAba(aba: 'resumo' | 'pagamento' | 'entrega'): void {
    this.fluxoAba = aba;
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
    this.entregaService.avancarRastreio(entrega.id).subscribe({
      next: (atualizada) => {
        this.aplicarEntrega(encomendaId, atualizada);
      },
      error: (err) => this.pushAlert('danger', err?.error?.message || 'Erro ao avançar rastreio.')
    });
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
          `Pagamento confirmado via ${meio === 'PIX' ? 'PIX' : 'boleto'}.`);
      },
      error: (err) => this.pushAlert('danger', err?.error?.message || 'Erro ao confirmar pagamento.')
    });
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
    this.entregas[encomendaId] = entrega;
    if (entrega?.atualLat != null && entrega?.atualLng != null) {
      if (!this.motoDisplay[encomendaId]) {
        this.motoDisplay[encomendaId] = { lat: Number(entrega.atualLat), lng: Number(entrega.atualLng) };
      }
    }
  }

  private carregarCobranca(encomendaId: number, abrirPainel: boolean): void {
    if (!encomendaId) {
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
      },
      error: () => {
        this.cobrancas[encomendaId] = null;
        this.cobrancaLoading[encomendaId] = false;
        if (abrirPainel) {
          this.pushAlert('danger', 'Cobrança ainda não encontrada para esta encomenda.');
        }
      }
    });
  }

  private carregarEntrega(encomendaId: number, abrirPainel: boolean): void {
    if (!encomendaId) {
      return;
    }
    this.entregaLoading[encomendaId] = true;
    this.entregaService.obterPorEncomenda(encomendaId).subscribe({
      next: (entrega) => {
        this.aplicarEntrega(encomendaId, entrega);
        this.entregaLoading[encomendaId] = false;
        if (abrirPainel) {
          this.painelEntregaId = encomendaId;
        }
        if (entrega?.tipo === 'ENTREGA_ENDERECO' && this.entregaEmAndamento(entrega.status)) {
          this.iniciarRastreioPolling(encomendaId);
          this.iniciarMotoAnim();
        }
      },
      error: () => {
        this.entregas[encomendaId] = null;
        this.entregaLoading[encomendaId] = false;
      }
    });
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
