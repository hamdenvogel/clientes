import { Component, OnDestroy, OnInit, TemplateRef } from '@angular/core';
import { DomSanitizer } from '@angular/platform-browser';
import { Router } from '@angular/router';
import { BsModalRef, BsModalService } from 'ngx-bootstrap/modal';
import { Alert } from 'src/app/alert';
import { Constants } from 'src/app/shared/constants';
import { BrindeService } from '../../brinde.service';
import { Brinde } from '../brinde';

@Component({
  selector: 'app-brinde-lista',
  templateUrl: './brinde-lista.component.html',
  styleUrls: ['./brinde-lista.component.css']
})
export class BrindeListaComponent implements OnInit, OnDestroy {

  brindes: Brinde[] = [];
  loading = true;
  listAlerts: Alert[] = [];
  modalRef?: BsModalRef;
  idExclusao = 0;
  filtro = '';
  readonly TimeOut = Constants.TIMEOUT;
  private objectUrls: string[] = [];

  constructor(
    private service: BrindeService,
    private sanitizer: DomSanitizer,
    private router: Router,
    private modalService: BsModalService
  ) {}

  ngOnInit(): void {
    this.carregar();
  }

  ngOnDestroy(): void {
    this.objectUrls.forEach(url => URL.revokeObjectURL(url));
  }

  get filtrados(): Brinde[] {
    const termo = (this.filtro || '').trim().toLowerCase();
    if (!termo) {
      return this.brindes;
    }
    return this.brindes.filter(b =>
      `${b.nome || ''} ${b.descricao || ''}`.toLowerCase().includes(termo)
    );
  }

  carregar(): void {
    this.loading = true;
    this.service.obterTodos().subscribe({
      next: (lista) => {
        this.brindes = lista || [];
        this.carregarFotos(this.brindes);
        this.loading = false;
      },
      error: (err) => {
        this.brindes = [];
        this.loading = false;
        this.pushAlert('danger', err?.error?.message || 'Não foi possível carregar os brindes.');
      }
    });
  }

  novoCadastro(): void {
    this.router.navigate(['/brinde/form']);
  }

  editar(id: number): void {
    this.router.navigate(['/brinde/form', id]);
  }

  openModal(template: TemplateRef<any>, id: number): void {
    this.idExclusao = id;
    this.modalRef = this.modalService.show(template, { class: 'modal-sm' });
  }

  confirmarExclusao(): void {
    this.service.deletar(this.idExclusao).subscribe({
      next: (res) => {
        this.modalRef?.hide();
        this.pushAlert('success', res?.mensagem || 'Brinde excluído.');
        this.carregar();
      },
      error: (err) => {
        this.modalRef?.hide();
        this.pushAlert('danger', err?.error?.message || 'Erro ao excluir brinde.');
      }
    });
  }

  private carregarFotos(lista: Brinde[]): void {
    this.objectUrls.forEach(url => URL.revokeObjectURL(url));
    this.objectUrls = [];
    (lista || []).forEach(brinde => {
      if (!brinde?.id || !brinde.temFoto) {
        brinde.fotoUrl = null;
        return;
      }
      this.service.obterFoto(brinde.id).subscribe({
        next: (blob) => {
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

  private pushAlert(type: string, msg: string): void {
    this.listAlerts = [{ type, msg, timeout: this.TimeOut }];
  }
}
