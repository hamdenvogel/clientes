import { Component, OnDestroy, OnInit } from '@angular/core';
import { DomSanitizer } from '@angular/platform-browser';
import { ActivatedRoute, Params, Router } from '@angular/router';
import { Observable } from 'rxjs';
import { Alert } from 'src/app/alert';
import { Constants } from 'src/app/shared/constants';
import { Produto } from '../../produto/produto';
import {
  disponivelParaOferta,
  labelStatusProduto,
  mensagemEstreia
} from '../../produto/status-produto';
import { ProdutoService } from '../../produto.service';
import { PratoDoDiaService } from '../../prato-do-dia.service';
import { PratoDoDia } from '../prato-do-dia';

@Component({
  selector: 'app-prato-do-dia-form',
  templateUrl: './prato-do-dia-form.component.html',
  styleUrls: ['./prato-do-dia-form.component.css']
})
export class PratoDoDiaFormComponent implements OnInit, OnDestroy {

  prato: PratoDoDia = new PratoDoDia();
  produtosComida: Produto[] = [];
  filtroProduto = '';
  id: number;
  listAlerts: Alert[] = [];
  readonly TimeOut = Constants.TIMEOUT;
  private objectUrls: string[] = [];
  /** Produto original ao abrir o form — detecta troca no save. */
  private produtoIdOriginal: number = null;

  readonly diasSemana = [
    { value: 1, label: 'Segunda-feira' },
    { value: 2, label: 'Terça-feira' },
    { value: 3, label: 'Quarta-feira' },
    { value: 4, label: 'Quinta-feira' },
    { value: 5, label: 'Sexta-feira' },
    { value: 6, label: 'Sábado' },
    { value: 7, label: 'Domingo' }
  ];

  constructor(
    private service: PratoDoDiaService,
    private produtoService: ProdutoService,
    private sanitizer: DomSanitizer,
    private router: Router,
    private activatedRoute: ActivatedRoute
  ) {
    this.prato.diaSemana = 1;
    this.prato.descontoPercentual = 10;
    this.prato.ativo = true;
    this.prato.titulo = '';
    this.prato.descricao = '';
  }

  ngOnInit(): void {
    this.carregarProdutosComida();
    const params: Observable<Params> = this.activatedRoute.params;
    params.subscribe(urlParams => {
      this.id = urlParams['id'] ? +urlParams['id'] : null;
      if (this.id) {
        this.service.obterPorId(this.id).subscribe({
          next: (res) => {
            this.prato = res;
            this.produtoIdOriginal = res?.produtoId != null ? +res.produtoId : null;
          },
          error: () => this.pushAlert('danger', 'Prato do dia não encontrado.')
        });
      } else {
        this.produtoIdOriginal = null;
      }
    });
  }

  ngOnDestroy(): void {
    this.objectUrls.forEach(url => URL.revokeObjectURL(url));
  }

  get produtosFiltrados(): Produto[] {
    const termo = (this.filtroProduto || '').trim().toLowerCase();
    let lista = this.produtosComida;
    if (termo) {
      lista = lista.filter(p =>
        `${p.descricao || ''} ${p.categoria || ''} ${p.sabor || ''}`.toLowerCase().includes(termo)
      );
    }
    return lista.slice().sort((a, b) => {
      const aOk = this.produtoOfertavel(a) ? 0 : 1;
      const bOk = this.produtoOfertavel(b) ? 0 : 1;
      return aOk - bOk || (a.descricao || '').localeCompare(b.descricao || '', 'pt-BR');
    });
  }

  onSubmit(): void {
    if (!this.validarLocal()) {
      return;
    }
    const trocouProduto = this.produtoIdOriginal != null
      && this.prato.produtoId != null
      && +this.produtoIdOriginal !== +this.prato.produtoId;
    // Se trocou o produto, força textos novos (backend também sincroniza).
    if ((trocouProduto || this.produtoIdOriginal == null) && this.produtoSelecionado) {
      this.sincronizarTextosComProduto(this.produtoSelecionado);
    }
    if (this.id) {
      this.prato.id = this.id;
      this.service.atualizar(this.prato).subscribe({
        next: (res) => {
          this.prato = res;
          this.produtoIdOriginal = res?.produtoId != null ? +res.produtoId : null;
          this.pushAlert('success',
            res?.infoResponseDTO?.mensagem || 'Prato do dia atualizado com sucesso.');
          this.router.navigate(['/prato-do-dia/lista']);
        },
        error: (err) => this.pushAlert('danger', this.msgErro(err))
      });
    } else {
      this.service.salvar(this.prato).subscribe({
        next: (res) => {
          this.prato = res;
          this.id = res.id;
          this.produtoIdOriginal = res?.produtoId != null ? +res.produtoId : null;
          this.pushAlert('success', res?.infoResponseDTO?.mensagem || 'Prato do dia criado com sucesso.');
          this.router.navigate(['/prato-do-dia/lista']);
        },
        error: (err) => this.pushAlert('danger', this.msgErro(err))
      });
    }
  }

  voltarParaListagem(): void {
    this.router.navigate(['/prato-do-dia/lista']);
  }

  selecionarProduto(prod: Produto): void {
    if (!prod?.id) {
      return;
    }
    this.prato.produtoId = +prod.id;
    this.prato.produtoDescricao = prod.descricao;
    this.prato.produtoCategoria = prod.categoria;
    this.prato.precoOriginal = prod.preco;
    this.prato.precoComDesconto = this.precoPreview;
    // Sempre alinha textos ao produto escolhido (evita residual do prato anterior).
    this.sincronizarTextosComProduto(prod);
  }

  sincronizarTextosComProduto(prod: Produto = this.produtoSelecionado): void {
    if (!prod) {
      return;
    }
    const dia = this.diasSemana.find(d => d.value === +this.prato.diaSemana);
    const diaCurto = (dia?.label || 'Dia').replace('-feira', '');
    const nomeCurto = (prod.descricao || 'prato').trim();
    this.prato.titulo = `${diaCurto} do ${nomeCurto}`.replace(/\s+/g, ' ').trim();
    if (prod.sabor) {
      this.prato.descricao = `${nomeCurto} (${prod.sabor}) — destaque do dia.`;
    } else {
      this.prato.descricao = `${nomeCurto} — destaque do dia.`;
    }
  }

  limparProduto(): void {
    this.prato.produtoId = null;
    this.prato.produtoDescricao = null;
    this.prato.produtoCategoria = null;
    this.prato.precoOriginal = null;
  }

  isProdutoSelecionado(prod: Produto): boolean {
    return !!prod?.id && +this.prato.produtoId === +prod.id;
  }

  produtoOfertavel(prod: Produto): boolean {
    return disponivelParaOferta(prod?.status, prod?.dataEstreia);
  }

  statusLabel(prod: Produto): string {
    return labelStatusProduto(prod?.status);
  }

  estreiaMsg(prod: Produto): string {
    return mensagemEstreia(prod?.status, prod?.dataEstreia);
  }

  get produtoSelecionado(): Produto | null {
    if (!this.prato.produtoId) {
      return null;
    }
    return this.produtosComida.find(p => p.id === +this.prato.produtoId) || null;
  }

  get precoPreview(): number | null {
    const prod = this.produtoSelecionado;
    if (!prod || prod.preco == null) {
      return this.prato.precoComDesconto ?? null;
    }
    const desc = Number(this.prato.descontoPercentual) || 0;
    return +(Number(prod.preco) * (1 - desc / 100)).toFixed(2);
  }

  formatPreco(value: number): string {
    if (value == null) {
      return '—';
    }
    return Number(value).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
  }

  private carregarProdutosComida(): void {
    this.produtoService.obterTodos().subscribe({
      next: (lista) => {
        this.produtosComida = (lista || [])
          .filter(p => !(p.categoria || '').trim().toLowerCase().includes('bebida')
            && (p.status || 'DISPONIVEL') !== 'DESCONTINUADO')
          .sort((a, b) => (a.descricao || '').localeCompare(b.descricao || '', 'pt-BR'));
        this.carregarMiniaturas(this.produtosComida);
      },
      error: () => this.produtosComida = []
    });
  }

  private carregarMiniaturas(produtos: Produto[]): void {
    this.objectUrls.forEach(url => URL.revokeObjectURL(url));
    this.objectUrls = [];
    (produtos || []).forEach(produto => {
      if (!produto?.id) {
        produto.fotoUrl = null;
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
        error: () => {
          produto.fotoUrl = null;
        }
      });
    });
  }

  private validarLocal(): boolean {
    if (!this.prato.titulo || !this.prato.titulo.trim()) {
      this.pushAlert('danger', 'Título é obrigatório.');
      return false;
    }
    if (!this.prato.diaSemana) {
      this.pushAlert('danger', 'Dia da semana é obrigatório.');
      return false;
    }
    if (!this.prato.produtoId) {
      this.pushAlert('danger', 'Selecione um produto de comida na lista.');
      return false;
    }
    if (this.prato.descontoPercentual == null || this.prato.descontoPercentual < 0 || this.prato.descontoPercentual > 100) {
      this.pushAlert('danger', 'Desconto deve estar entre 0 e 100%.');
      return false;
    }
    return true;
  }

  private msgErro(err: any): string {
    return err?.error?.message
      || err?.error?.mensagem
      || err?.message
      || 'Não foi possível salvar o prato do dia.';
  }

  private pushAlert(type: string, msg: string): void {
    this.listAlerts = [{
      type,
      msg,
      timeout: this.TimeOut
    }];
  }
}
