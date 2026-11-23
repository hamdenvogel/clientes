import { Component, OnDestroy, OnInit } from '@angular/core';
import { DomSanitizer } from '@angular/platform-browser';
import { ActivatedRoute, Params, Router } from '@angular/router';
import { Observable } from 'rxjs';
import { Alert } from 'src/app/alert';
import { Constants } from 'src/app/shared/constants';
import { Produto } from '../../produto/produto';
import { disponivelParaOferta } from '../../produto/status-produto';
import { ProdutoService } from '../../produto.service';
import { DestaqueDoDiaService } from '../../destaque-do-dia.service';
import { DestaqueDoDia } from '../destaque-do-dia';

@Component({
  selector: 'app-destaque-do-dia-form',
  templateUrl: './destaque-do-dia-form.component.html',
  styleUrls: ['./destaque-do-dia-form.component.css']
})
export class DestaqueDoDiaFormComponent implements OnInit, OnDestroy {

  destaque: DestaqueDoDia = new DestaqueDoDia();
  produtos: Produto[] = [];
  filtroProduto = '';
  id: number;
  listAlerts: Alert[] = [];
  readonly TimeOut = Constants.TIMEOUT;
  private objectUrls: string[] = [];

  constructor(
    private service: DestaqueDoDiaService,
    private produtoService: ProdutoService,
    private sanitizer: DomSanitizer,
    private router: Router,
    private activatedRoute: ActivatedRoute
  ) {
    this.destaque.dataDestaque = this.hojeIso();
    this.destaque.ordem = 1;
    this.destaque.ativo = true;
    this.destaque.titulo = '';
    this.destaque.descricao = '';
  }

  ngOnInit(): void {
    this.carregarProdutos();
    const params: Observable<Params> = this.activatedRoute.params;
    params.subscribe(urlParams => {
      this.id = urlParams['id'] ? +urlParams['id'] : null;
      if (this.id) {
        this.service.obterPorId(this.id).subscribe({
          next: (res) => {
            this.destaque = res;
            if (this.destaque.dataDestaque) {
              this.destaque.dataDestaque = String(this.destaque.dataDestaque).substring(0, 10);
            }
          },
          error: () => this.pushAlert('danger', 'Destaque do dia não encontrado.')
        });
      }
    });
  }

  ngOnDestroy(): void {
    this.objectUrls.forEach(url => URL.revokeObjectURL(url));
  }

  get produtosFiltrados(): Produto[] {
    const termo = (this.filtroProduto || '').trim().toLowerCase();
    let lista = this.produtos;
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
    if (!this.destaque?.produtoId) {
      return null;
    }
    return this.produtos.find(p => +p.id === +this.destaque.produtoId) || null;
  }

  selecionarProduto(produto: Produto): void {
    if (!produto?.id) {
      return;
    }
    this.destaque.produtoId = produto.id;
    this.destaque.produtoDescricao = produto.descricao;
    this.destaque.produtoCategoria = produto.categoria;
    this.destaque.produtoPreco = produto.preco;
    if (!this.destaque.titulo || !this.id) {
      this.destaque.titulo = produto.descricao;
    }
    if (!this.destaque.descricao || !this.id) {
      this.destaque.descricao = produto.sabor
        ? `${produto.descricao} (${produto.sabor}) — destaque do dia.`
        : `${produto.descricao} — destaque do dia.`;
    }
  }

  onSubmit(): void {
    if (!this.destaque.dataDestaque) {
      this.pushAlert('danger', 'Informe a data do destaque.');
      return;
    }
    if (!this.destaque.ordem || this.destaque.ordem < 1 || this.destaque.ordem > 3) {
      this.pushAlert('danger', 'Ordem deve ser 1, 2 ou 3.');
      return;
    }
    if (!this.destaque.titulo?.trim()) {
      this.pushAlert('danger', 'Informe o título.');
      return;
    }
    if (!this.destaque.produtoId) {
      this.pushAlert('danger', 'Selecione um produto.');
      return;
    }

    const req$ = this.id
      ? this.service.atualizar(this.destaque)
      : this.service.salvar(this.destaque);

    req$.subscribe({
      next: (res) => {
        this.pushAlert('success', res?.infoResponseDTO?.mensagem || 'Salvo com sucesso.');
        setTimeout(() => this.router.navigate(['/destaque-do-dia/lista']), 700);
      },
      error: (err) => this.pushAlert('danger', err?.error?.message || 'Erro ao salvar destaque.')
    });
  }

  voltar(): void {
    this.router.navigate(['/destaque-do-dia/lista']);
  }

  formatPreco(value: number): string {
    if (value == null) {
      return '—';
    }
    return Number(value).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
  }

  private carregarProdutos(): void {
    this.produtoService.obterTodos().subscribe({
      next: (lista) => {
        this.produtos = lista || [];
        this.carregarMiniaturas(this.produtos);
      },
      error: () => this.produtos = []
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

  private hojeIso(): string {
    const d = new Date();
    const pad = (n: number) => String(n).padStart(2, '0');
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
  }

  private pushAlert(type: string, msg: string): void {
    this.listAlerts = [{ type, msg, timeout: this.TimeOut }];
  }
}
