import { Component, OnDestroy, OnInit } from '@angular/core';
import { DomSanitizer } from '@angular/platform-browser';
import { Router } from '@angular/router';
import { Alert } from 'src/app/alert';
import { Constants } from 'src/app/shared/constants';
import { DestaqueDoDiaService } from '../../destaque-do-dia.service';
import { ProdutoService } from '../../produto.service';
import { DestaqueDoDia } from '../destaque-do-dia';

@Component({
  selector: 'app-destaque-do-dia-lista',
  templateUrl: './destaque-do-dia-lista.component.html',
  styleUrls: ['./destaque-do-dia-lista.component.css']
})
export class DestaqueDoDiaListaComponent implements OnInit, OnDestroy {

  destaques: DestaqueDoDia[] = [];
  loading = true;
  listAlerts: Alert[] = [];
  readonly TimeOut = Constants.TIMEOUT;
  private objectUrls: string[] = [];

  constructor(
    private service: DestaqueDoDiaService,
    private produtoService: ProdutoService,
    private sanitizer: DomSanitizer,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.carregar();
  }

  ngOnDestroy(): void {
    this.objectUrls.forEach(url => URL.revokeObjectURL(url));
  }

  carregar(): void {
    this.loading = true;
    this.service.obterTodos().subscribe({
      next: (lista) => {
        this.destaques = lista || [];
        this.carregarMiniaturas(this.destaques);
        this.loading = false;
      },
      error: () => {
        this.destaques = [];
        this.loading = false;
        this.pushAlert('danger', 'Não foi possível carregar os destaques do dia.');
      }
    });
  }

  novo(): void {
    this.router.navigate(['/destaque-do-dia/form']);
  }

  editar(id: number): void {
    this.router.navigate(['/destaque-do-dia/form', id]);
  }

  deletar(destaque: DestaqueDoDia): void {
    if (!destaque?.id || !confirm(`Excluir o destaque "${destaque.titulo}"?`)) {
      return;
    }
    this.service.deletar(destaque.id).subscribe({
      next: (res) => {
        this.pushAlert('success', res?.mensagem || 'Destaque excluído.');
        this.carregar();
      },
      error: (err) => this.pushAlert('danger', err?.error?.message || 'Erro ao excluir.')
    });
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
    const parts = String(value).substring(0, 10).split('-');
    if (parts.length !== 3) {
      return value;
    }
    return `${parts[2]}/${parts[1]}/${parts[0]}`;
  }

  private carregarMiniaturas(lista: DestaqueDoDia[]): void {
    (lista || []).forEach(item => {
      if (!item?.produtoId) {
        return;
      }
      this.produtoService.obterImagemPrincipal(item.produtoId).subscribe({
        next: (blob: Blob) => {
          if (!blob || blob.size === 0 || (blob.type && !blob.type.startsWith('image/'))) {
            item.fotoUrl = null;
            return;
          }
          const objectUrl = URL.createObjectURL(blob);
          this.objectUrls.push(objectUrl);
          item.fotoUrl = this.sanitizer.bypassSecurityTrustUrl(objectUrl);
        },
        error: () => item.fotoUrl = null
      });
    });
  }

  private pushAlert(type: string, msg: string): void {
    this.listAlerts = [{ type, msg, timeout: this.TimeOut }];
  }
}
