import { Component, HostListener, OnDestroy, OnInit, TemplateRef } from '@angular/core';
import { DomSanitizer } from '@angular/platform-browser';
import { Router } from '@angular/router';
import { BsModalRef, BsModalService } from 'ngx-bootstrap/modal';
import { Alert } from 'src/app/alert';
import { OrderFields } from 'src/app/order-fields';
import { Constants } from 'src/app/shared/constants';
import { ProdutoService } from '../../produto.service';
import { PratoDoDiaService } from '../../prato-do-dia.service';
import { PratoDoDia } from '../prato-do-dia';

type ModoVisualizacao = 'galeria' | 'lista';

@Component({
  selector: 'app-prato-do-dia-lista',
  templateUrl: './prato-do-dia-lista.component.html',
  styleUrls: ['./prato-do-dia-lista.component.css']
})
export class PratoDoDiaListaComponent implements OnInit, OnDestroy {

  pratos: PratoDoDia[] = [];
  pratosCopy: PratoDoDia[] = [];
  loading = true;
  listAlerts: Alert[] = [];
  modalRef?: BsModalRef;
  idExclusao = 0;
  pratoZoom: PratoDoDia = null;
  zoomIndex = 0;
  modoVisualizacao: ModoVisualizacao = 'galeria';
  orderFields: OrderFields[] = [];
  imgAsc = '../assets/arrow-asc.png';
  imgDesc = '../assets/arrow-desc.png';
  readonly TimeOut = Constants.TIMEOUT;
  /** Dia ISO atual (1=Seg … 7=Dom) — destaca o card de hoje. */
  readonly diaHoje = ((d) => (d === 0 ? 7 : d))(new Date().getDay());
  private objectUrls: string[] = [];

  constructor(
    private service: PratoDoDiaService,
    private produtoService: ProdutoService,
    private sanitizer: DomSanitizer,
    private router: Router,
    private modalService: BsModalService
  ) {}

  ngOnInit(): void {
    ['diaSemana', 'titulo', 'produtoDescricao', 'descontoPercentual', 'precoComDesconto', 'ativo']
      .forEach((field, index) => {
        this.orderFields.push({
          field,
          sortAsc: false,
          current: false,
          arrow: this.imgAsc,
          index
        });
      });
    this.carregar();
  }

  ngOnDestroy(): void {
    this.objectUrls.forEach(url => URL.revokeObjectURL(url));
  }

  compare = (
    v1: string | number | boolean | Date,
    v2: string | number | boolean | Date
  ) => (v1 < v2 ? -1 : v1 > v2 ? 1 : 0);

  onSort(column: string): void {
    this.orderFields.forEach(o => o.current = false);
    const objIndex = this.orderFields.findIndex(obj => obj.field === column);
    if (objIndex === -1) {
      return;
    }
    this.orderFields[objIndex].sortAsc = !this.orderFields[objIndex].sortAsc;
    this.orderFields[objIndex].current = true;
    const isAsc = this.orderFields[objIndex].sortAsc;
    this.orderFields[objIndex].arrow = isAsc ? this.imgAsc : this.imgDesc;

    this.pratos = [...this.pratosCopy].sort((a, b) => {
      const res = this.compare(a[column], b[column]);
      return isAsc ? res : -res;
    });
  }

  carregar(): void {
    this.loading = true;
    this.service.obterTodos().subscribe({
      next: (lista) => {
        this.pratosCopy = [...(lista || [])];
        this.pratos = [...this.pratosCopy];
        this.carregarMiniaturas(this.pratos);
        this.loading = false;
        const diaField = this.orderFields.find(o => o.field === 'diaSemana');
        if (diaField) {
          diaField.sortAsc = false;
        }
        this.onSort('diaSemana');
      },
      error: (err) => {
        this.pratos = [];
        this.pratosCopy = [];
        this.loading = false;
        this.pushAlert('danger', err?.error?.message || 'Não foi possível carregar os pratos do dia.');
      }
    });
  }

  definirModo(modo: ModoVisualizacao): void {
    this.modoVisualizacao = modo;
  }

  isHoje(prato: PratoDoDia): boolean {
    return !!prato && +prato.diaSemana === this.diaHoje;
  }

  /** Destaque compacto do prato cadastrado para o dia atual. */
  get pratoHoje(): PratoDoDia | null {
    return this.pratos.find(p => this.isHoje(p)) || null;
  }

  statusLabel(prato: PratoDoDia): string {
    if (prato?.vagaDisponivel) {
      return 'Vaga disponível';
    }
    return prato?.ativo ? 'Ativo' : 'Inativo';
  }

  novoCadastro(): void {
    this.router.navigate(['/prato-do-dia/form']);
  }

  editar(id: number): void {
    this.router.navigate(['/prato-do-dia/form', id]);
  }

  openModal(template: TemplateRef<any>, id: number): void {
    this.idExclusao = id;
    this.modalRef = this.modalService.show(template, { class: 'modal-sm' });
  }

  confirmarExclusao(): void {
    this.service.deletar(this.idExclusao).subscribe({
      next: (res) => {
        this.modalRef?.hide();
        this.pushAlert('success', res?.mensagem || 'Prato do dia excluído com sucesso.');
        this.carregar();
      },
      error: (err) => {
        this.modalRef?.hide();
        this.pushAlert('danger', err?.error?.message || 'Erro ao excluir o prato do dia.');
      }
    });
  }

  abrirZoom(template: TemplateRef<any>, prato: PratoDoDia): void {
    if (!prato?.fotoUrl) {
      return;
    }
    const index = this.pratos.findIndex(p => p?.id === prato.id);
    this.zoomIndex = index >= 0 ? index : 0;
    this.pratoZoom = this.pratos[this.zoomIndex] || prato;
    this.modalRef = this.modalService.show(template, {
      class: 'modal-dialog-centered prato-zoom-dialog',
      backdrop: true,
      keyboard: true
    });
  }

  fecharZoom(): void {
    this.modalRef?.hide();
    this.pratoZoom = null;
  }

  get podeZoomAnterior(): boolean {
    return this.zoomIndex > 0;
  }

  get podeZoomProximo(): boolean {
    return this.zoomIndex < this.pratos.length - 1;
  }

  zoomAnterior(): void {
    if (!this.podeZoomAnterior) {
      return;
    }
    this.zoomIndex -= 1;
    this.pratoZoom = this.pratos[this.zoomIndex];
  }

  zoomProximo(): void {
    if (!this.podeZoomProximo) {
      return;
    }
    this.zoomIndex += 1;
    this.pratoZoom = this.pratos[this.zoomIndex];
  }

  @HostListener('document:keydown', ['$event'])
  onDocumentKeydown(event: KeyboardEvent): void {
    if (!this.pratoZoom) {
      return;
    }
    if (event.key === 'Escape') {
      this.fecharZoom();
      return;
    }
    if (event.key === 'ArrowLeft') {
      event.preventDefault();
      this.zoomAnterior();
      return;
    }
    if (event.key === 'ArrowRight') {
      event.preventDefault();
      this.zoomProximo();
    }
  }

  formatPreco(value: number): string {
    if (value == null) {
      return '—';
    }
    return Number(value).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
  }

  private carregarMiniaturas(pratos: PratoDoDia[]): void {
    this.objectUrls.forEach(url => URL.revokeObjectURL(url));
    this.objectUrls = [];
    (pratos || []).forEach(prato => {
      if (!prato?.produtoId) {
        prato.fotoUrl = null;
        return;
      }
      this.produtoService.obterImagemPrincipal(prato.produtoId).subscribe({
        next: (blob: Blob) => {
          if (!blob || blob.size === 0 || (blob.type && !blob.type.startsWith('image/'))) {
            prato.fotoUrl = null;
            return;
          }
          const objectUrl = URL.createObjectURL(blob);
          this.objectUrls.push(objectUrl);
          prato.fotoUrl = this.sanitizer.bypassSecurityTrustUrl(objectUrl);
        },
        error: () => {
          prato.fotoUrl = null;
        }
      });
    });
  }

  private pushAlert(type: string, msg: string): void {
    this.listAlerts = [{
      type,
      msg,
      timeout: this.TimeOut
    }];
  }
}
