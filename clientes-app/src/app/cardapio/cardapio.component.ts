import { Component, HostListener, OnDestroy, OnInit } from '@angular/core';
import { DomSanitizer } from '@angular/platform-browser';
import { Produto } from '../produto/produto';
import {
  disponivelParaOferta,
  isEstreiaFutura,
  labelStatusProduto,
  mensagemEstreia,
  visivelNoCardapio
} from '../produto/status-produto';
import { ProdutoService } from '../produto.service';
import { PratoDoDia } from '../prato-do-dia/prato-do-dia';
import { PratoDoDiaService } from '../prato-do-dia.service';
import { DestaqueDoDia } from '../destaque-do-dia/destaque-do-dia';
import { DestaqueDoDiaService } from '../destaque-do-dia.service';

interface CardapioSecao {
  categoria: string;
  itens: Produto[];
}

@Component({
  selector: 'app-cardapio',
  templateUrl: './cardapio.component.html',
  styleUrls: ['./cardapio.component.css']
})
export class CardapioComponent implements OnInit, OnDestroy {

  loading = true;
  pesquisa = '';
  categoriaAtiva = '';
  produtos: Produto[] = [];
  secoes: CardapioSecao[] = [];
  categorias: string[] = [];
  itensVisiveis: Produto[] = [];
  pratoHoje: PratoDoDia = null;
  carregandoPrato = false;
  destaquesHoje: DestaqueDoDia[] = [];

  modalAberto = false;
  modalIndex = 0;
  modalAnimando = false;

  private objectUrls: string[] = [];

  private readonly iconesPorCategoria: { [key: string]: string } = {
    'Pães': 'fa-bread-slice',
    'Salgados': 'fa-drumstick-bite',
    'Bolos': 'fa-birthday-cake',
    'Doces': 'fa-cookie',
    'Bebidas': 'fa-coffee',
    'Folhados': 'fa-cheese',
    'Pizzas': 'fa-pizza-slice',
    'Lanches': 'fa-hamburger',
    'Outros': 'fa-utensils'
  };

  constructor(
    private produtoService: ProdutoService,
    private pratoDoDiaService: PratoDoDiaService,
    private destaqueDoDiaService: DestaqueDoDiaService,
    private sanitizer: DomSanitizer
  ) {}

  ngOnInit(): void {
    this.carregar();
  }

  get favoritos(): Produto[] {
    return this.produtosVisiveisBase().filter(p => !!p.favorito).slice(0, 8);
  }

  get gourmets(): Produto[] {
    return this.produtosVisiveisBase().filter(p => !!p.gourmet).slice(0, 8);
  }

  get sobremesasEspeciais(): Produto[] {
    return this.produtosVisiveisBase().filter(p => !!p.sobremesaEspecial).slice(0, 8);
  }

  ngOnDestroy(): void {
    this.objectUrls.forEach(url => URL.revokeObjectURL(url));
  }

  carregar(): void {
    this.loading = true;
    this.fecharModal();
    this.carregarPratoHoje();
    this.carregarDestaquesHoje();
    this.produtoService.obterTodos().subscribe({
      next: (lista) => {
        this.produtos = (lista || []).slice().sort((a, b) =>
          (a.descricao || '').localeCompare(b.descricao || '', 'pt-BR')
        );
        this.categorias = Array.from(
          new Set(
            this.produtos
              .map(p => (p.categoria || 'Outros').trim() || 'Outros')
              .filter(cat => !this.isCategoriaNatalina(cat))
          )
        ).sort((a, b) => a.localeCompare(b, 'pt-BR'));
        this.montarSecoes();
        // Libera a tela assim que a lista chega; fotos entram em background.
        this.loading = false;
        const prioridade = (this.itensVisiveis || []).slice(0, 16);
        const restante = this.produtos.filter(p => !prioridade.some(x => x.id === p.id));
        this.carregarMiniaturas(prioridade, () => {
          if (restante.length) {
            this.carregarMiniaturas(restante);
          }
        });
      },
      error: () => {
        this.produtos = [];
        this.secoes = [];
        this.itensVisiveis = [];
        this.loading = false;
      }
    });
  }

  carregarPratoHoje(): void {
    this.carregandoPrato = true;
    this.pratoHoje = null;
    this.pratoDoDiaService.obterDeHoje().subscribe({
      next: (prato) => {
        // Nova referência — evita residual de título/foto do prato anterior.
        this.pratoHoje = { ...prato, fotoUrl: null };
        this.carregandoPrato = false;
        if (prato?.produtoId) {
          this.carregarFotoPrato(this.pratoHoje);
        }
      },
      error: () => {
        this.pratoHoje = null;
        this.carregandoPrato = false;
      }
    });
  }

  carregarDestaquesHoje(): void {
    this.destaqueDoDiaService.obterDeHoje().subscribe({
      next: (lista) => {
        this.destaquesHoje = lista || [];
        this.carregarMiniaturasDestaques(this.destaquesHoje);
      },
      error: () => this.destaquesHoje = []
    });
  }

  private produtosVisiveisBase(): Produto[] {
    return (this.produtos || []).filter(p =>
      visivelNoCardapio(p.status) && !this.isCategoriaNatalina(p.categoria)
    );
  }

  private carregarMiniaturasDestaques(lista: DestaqueDoDia[]): void {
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

  private carregarFotoPrato(prato: PratoDoDia): void {
    if (!prato?.produtoId) {
      prato.fotoUrl = null;
      return;
    }
    const produtoIdEsperado = +prato.produtoId;
    this.produtoService.obterImagemPrincipal(produtoIdEsperado).subscribe({
      next: (blob: Blob) => {
        // Descarta resposta atrasada se o destaque já mudou.
        if (!this.pratoHoje || +this.pratoHoje.produtoId !== produtoIdEsperado) {
          return;
        }
        if (!blob || blob.size === 0 || (blob.type && !blob.type.startsWith('image/'))) {
          this.pratoHoje.fotoUrl = null;
          return;
        }
        const objectUrl = URL.createObjectURL(blob);
        this.objectUrls.push(objectUrl);
        this.pratoHoje.fotoUrl = this.sanitizer.bypassSecurityTrustUrl(objectUrl);
      },
      error: () => {
        if (this.pratoHoje && +this.pratoHoje.produtoId === produtoIdEsperado) {
          this.pratoHoje.fotoUrl = null;
        }
      }
    });
  }

  onPesquisar(): void {
    this.montarSecoes();
  }

  selecionarCategoria(categoria: string): void {
    if (!categoria) {
      this.categoriaAtiva = '';
    } else {
      this.categoriaAtiva = this.categoriaAtiva === categoria ? '' : categoria;
    }
    this.montarSecoes();
  }

  limparFiltros(): void {
    this.pesquisa = '';
    this.categoriaAtiva = '';
    this.montarSecoes();
  }

  imprimir(): void {
    this.fecharModal();
    window.print();
  }

  iconeCategoria(categoria: string): string {
    return this.iconesPorCategoria[categoria] || 'fa-utensils';
  }

  formatPreco(value: number): string {
    if (value == null) {
      return '—';
    }
    return Number(value).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
  }

  get totalVisiveis(): number {
    return this.itensVisiveis.length;
  }

  get totalLancamentos(): number {
    return this.itensVisiveis.filter(i => !!i.lancamento).length;
  }

  get totalEstreias(): number {
    return this.itensVisiveis.filter(i => i.status === 'ESTREIA').length;
  }

  get pratoHojeVago(): boolean {
    return !!this.pratoHoje?.vagaDisponivel;
  }

  labelStatus(produto: Produto): string {
    return labelStatusProduto(produto?.status);
  }

  msgEstreia(produto: Produto): string {
    return mensagemEstreia(produto?.status, produto?.dataEstreia);
  }

  ehEstreiaFutura(produto: Produto): boolean {
    return isEstreiaFutura(produto?.status, produto?.dataEstreia);
  }

  produtoOfertavel(produto: Produto): boolean {
    return disponivelParaOferta(produto?.status, produto?.dataEstreia);
  }

  get modalProduto(): Produto | null {
    return this.itensVisiveis[this.modalIndex] || null;
  }

  get podeModalAnterior(): boolean {
    return this.modalIndex > 0;
  }

  get podeModalProximo(): boolean {
    return this.modalIndex < this.itensVisiveis.length - 1;
  }

  abrirModal(produto: Produto): void {
    const index = this.itensVisiveis.findIndex(p => p?.id === produto?.id);
    this.modalIndex = index >= 0 ? index : 0;
    this.modalAberto = true;
    this.pulseModal();
  }

  fecharModal(): void {
    this.modalAberto = false;
  }

  modalAnterior(): void {
    if (!this.podeModalAnterior) {
      return;
    }
    this.modalIndex -= 1;
    this.pulseModal();
  }

  modalProximo(): void {
    if (!this.podeModalProximo) {
      return;
    }
    this.modalIndex += 1;
    this.pulseModal();
  }

  @HostListener('document:keydown', ['$event'])
  onDocumentKeydown(event: KeyboardEvent): void {
    if (!this.modalAberto) {
      return;
    }
    if (event.key === 'Escape') {
      this.fecharModal();
      return;
    }
    if (event.key === 'ArrowLeft') {
      event.preventDefault();
      this.modalAnterior();
      return;
    }
    if (event.key === 'ArrowRight') {
      event.preventDefault();
      this.modalProximo();
    }
  }

  private pulseModal(): void {
    this.modalAnimando = true;
    setTimeout(() => this.modalAnimando = false, 220);
  }

  private isCategoriaNatalina(categoria: string): boolean {
    return (categoria || '').toLowerCase().includes('natal');
  }

  private montarSecoes(): void {
    const termo = (this.pesquisa || '').trim().toLowerCase();
    const filtrados = this.produtos.filter(p => {
      if (!visivelNoCardapio(p.status)) {
        return false;
      }
      const cat = (p.categoria || 'Outros').trim() || 'Outros';
      // Natalinos ficam na página dedicada /natalinos
      if (this.isCategoriaNatalina(cat)) {
        return false;
      }
      if (this.categoriaAtiva && cat !== this.categoriaAtiva) {
        return false;
      }
      if (!termo) {
        return true;
      }
      const blob = `${p.descricao || ''} ${p.sabor || ''} ${cat}`.toLowerCase();
      return blob.includes(termo);
    });

    const mapa = new Map<string, Produto[]>();
    filtrados.forEach(p => {
      const cat = (p.categoria || 'Outros').trim() || 'Outros';
      if (!mapa.has(cat)) {
        mapa.set(cat, []);
      }
      mapa.get(cat).push(p);
    });

    this.secoes = Array.from(mapa.entries())
      .map(([categoria, itens]) => ({
        categoria,
        itens: itens.slice().sort((a, b) =>
          Number(b.status === 'ESTREIA') - Number(a.status === 'ESTREIA')
          || Number(!!b.lancamento) - Number(!!a.lancamento)
          || (a.descricao || '').localeCompare(b.descricao || '', 'pt-BR'))
      }))
      .sort((a, b) => a.categoria.localeCompare(b.categoria, 'pt-BR'));

    this.itensVisiveis = this.secoes.reduce((acc, secao) => acc.concat(secao.itens), [] as Produto[]);
    if (this.modalAberto && this.modalIndex >= this.itensVisiveis.length) {
      this.fecharModal();
    }
  }

  private carregarMiniaturas(produtos: Produto[], done?: () => void): void {
    const items = (produtos || []).filter(produto => !!produto?.id);
    if (!items.length) {
      if (done) {
        done();
      }
      return;
    }

    // Limita concorrência para não saturar a API / conexão.
    const concurrency = 4;
    let index = 0;
    let active = 0;
    let finished = 0;

    const pump = () => {
      while (active < concurrency && index < items.length) {
        const produto = items[index++];
        active += 1;
        if (!produto.fotoUrl) {
          produto.fotoUrl = null;
        }
        this.produtoService.obterImagemPrincipal(produto.id).subscribe({
          next: (blob: Blob) => {
            if (!blob || blob.size === 0 || (blob.type && !blob.type.startsWith('image/'))) {
              produto.fotoUrl = null;
            } else {
              const objectUrl = URL.createObjectURL(blob);
              this.objectUrls.push(objectUrl);
              produto.fotoUrl = this.sanitizer.bypassSecurityTrustUrl(objectUrl);
            }
            active -= 1;
            finished += 1;
            if (finished >= items.length) {
              if (done) {
                done();
              }
            } else {
              pump();
            }
          },
          error: () => {
            produto.fotoUrl = null;
            active -= 1;
            finished += 1;
            if (finished >= items.length) {
              if (done) {
                done();
              }
            } else {
              pump();
            }
          }
        });
      }
    };

    pump();
  }
}
