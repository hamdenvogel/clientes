import { Component, HostListener, OnDestroy, OnInit } from '@angular/core';
import { DomSanitizer } from '@angular/platform-browser';
import { Router } from '@angular/router';
import { Produto } from '../produto/produto';
import { visivelNoCardapio } from '../produto/status-produto';
import { PadariaEnriquecerResultado, ProdutoService } from '../produto.service';

interface NatalinosSecao {
  categoria: string;
  itens: Produto[];
}

type OrdenacaoNatal = 'nome-asc' | 'nome-desc' | 'preco-asc' | 'preco-desc' | 'codigo-asc';

@Component({
  selector: 'app-natalinos',
  templateUrl: './natalinos.component.html',
  styleUrls: ['./natalinos.component.css']
})
export class NatalinosComponent implements OnInit, OnDestroy {

  loading = true;
  enriquecendo = false;
  pesquisa = '';
  categoriaAtiva = '';
  ordenacao: OrdenacaoNatal = 'nome-asc';
  produtos: Produto[] = [];
  secoes: NatalinosSecao[] = [];
  categorias: string[] = [];
  sugestoes: Produto[] = [];
  sugestoesAbertas = false;
  mensagem: string = null;
  mensagemErro: string = null;

  modalAberto = false;
  modalProduto: Produto = null;

  readonly opcoesOrdenacao: { value: OrdenacaoNatal; label: string }[] = [
    { value: 'nome-asc', label: 'Nome (A→Z)' },
    { value: 'nome-desc', label: 'Nome (Z→A)' },
    { value: 'preco-asc', label: 'Menor preço' },
    { value: 'preco-desc', label: 'Maior preço' },
    { value: 'codigo-asc', label: 'Código' }
  ];

  private objectUrls: string[] = [];

  private readonly ordemCategorias = [
    'Carnes Natalinas',
    'Acompanhamentos Natalinos',
    'Doces Natalinos',
    'Salgados Natalinos',
    'Kits Natalinos'
  ];

  private readonly iconesPorCategoria: { [key: string]: string } = {
    'Kits Natalinos': 'fa-gift',
    'Carnes Natalinas': 'fa-drumstick-bite',
    'Acompanhamentos Natalinos': 'fa-utensils',
    'Doces Natalinos': 'fa-cookie',
    'Salgados Natalinos': 'fa-cheese'
  };

  constructor(
    private produtoService: ProdutoService,
    private sanitizer: DomSanitizer,
    private router: Router
  ) {}

  private mensagemPosSalvar: string = null;

  ngOnInit(): void {
    this.mensagemPosSalvar =
      (this.router.getCurrentNavigation()?.extras?.state as { mensagem?: string })?.mensagem
      || (history.state && history.state.mensagem)
      || null;
    this.carregar();
  }

  ngOnDestroy(): void {
    this.objectUrls.forEach(url => URL.revokeObjectURL(url));
  }

  get totalItens(): number {
    return this.secoes.reduce((acc, s) => acc + s.itens.length, 0);
  }

  get totalKits(): number {
    return this.produtos.filter(p => this.isKit(p)).length;
  }

  carregar(): void {
    this.loading = true;
    this.mensagemErro = null;
    this.fecharModal();
    this.fecharSugestoes();
    this.produtoService.obterTodos().subscribe({
      next: (lista) => {
        this.produtos = (lista || [])
          .filter(p => this.isNatalino(p) && visivelNoCardapio(p.status))
          .slice();
        this.atualizarCategorias();
        this.montarSecoes();
        // Libera a tela com a lista; fotos carregam em background.
        this.loading = false;
        if (this.mensagemPosSalvar) {
          this.mensagem = this.mensagemPosSalvar;
          this.mensagemPosSalvar = null;
        } else if (!this.produtos.length) {
          this.mensagem = 'Nenhum item natalino cadastrado. Clique em “Carregar cardápio + fotos”.';
        } else {
          this.mensagem = null;
        }
        const prioridade = this.secoes.reduce((acc, s) => acc.concat(s.itens), [] as Produto[]).slice(0, 16);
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
        this.categorias = [];
        this.loading = false;
        this.mensagemErro = 'Não foi possível carregar o cardápio natalino.';
      }
    });
  }

  carregarCatalogo(): void {
    this.enriquecendo = true;
    this.mensagem = null;
    this.mensagemErro = null;
    this.produtoService.enriquecerNatalinos(50, true).subscribe({
      next: (res: PadariaEnriquecerResultado) => {
        this.enriquecendo = false;
        this.mensagem = res?.mensagem || 'Cardápio natalino atualizado.';
        this.carregar();
      },
      error: (err) => {
        this.enriquecendo = false;
        this.mensagemErro = err?.error?.message || 'Falha ao carregar o catálogo natalino.';
      }
    });
  }

  onPesquisar(): void {
    this.atualizarSugestoes();
    this.montarSecoes();
  }

  onFocarPesquisa(): void {
    this.atualizarSugestoes();
  }

  selecionarSugestao(p: Produto): void {
    this.pesquisa = p.descricao || '';
    this.fecharSugestoes();
    this.montarSecoes();
    this.abrirModal(p);
  }

  selecionarCategoria(categoria: string): void {
    if (!categoria) {
      this.categoriaAtiva = '';
    } else {
      this.categoriaAtiva = this.categoriaAtiva === categoria ? '' : categoria;
    }
    this.montarSecoes();
  }

  onOrdenar(): void {
    this.montarSecoes();
  }

  limparFiltros(): void {
    this.pesquisa = '';
    this.categoriaAtiva = '';
    this.ordenacao = 'nome-asc';
    this.fecharSugestoes();
    this.montarSecoes();
  }

  imprimir(): void {
    this.fecharModal();
    this.fecharSugestoes();
    window.print();
  }

  iconeCategoria(categoria: string): string {
    return this.iconesPorCategoria[categoria] || 'fa-star';
  }

  labelCategoriaCurta(categoria: string): string {
    return (categoria || '')
      .replace(' Natalinos', '')
      .replace(' Natalinas', '')
      .trim() || categoria;
  }

  contagemCategoria(categoria: string): number {
    return this.produtos.filter(p => (p.categoria || '') === categoria).length;
  }

  isKit(p: Produto): boolean {
    return (p?.categoria || '').toLowerCase().includes('kit') || (p?.tamanho || '').toUpperCase() === 'KIT';
  }

  formatPreco(valor: number): string {
    if (valor == null || isNaN(+valor)) {
      return '—';
    }
    return (+valor).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
  }

  labelUnidade(p: Produto): string {
    const t = (p?.tamanho || 'UN').toUpperCase();
    if (t === 'KG') {
      return 'kg';
    }
    if (t === 'KIT') {
      return 'kit';
    }
    if (t === 'P' || t === 'G') {
      return t === 'P' ? 'pequeno' : 'grande';
    }
    return 'un';
  }

  resumoCard(p: Produto): string {
    if (p?.sabor) {
      return p.sabor;
    }
    const linhas = this.linhasDetalhe(p);
    if (!linhas.length) {
      return p?.categoria || '';
    }
    return linhas[0];
  }

  linhasDetalhe(p: Produto): string[] {
    const raw = (p?.detalhes || '').trim();
    if (!raw) {
      return [];
    }
    return raw.split(/\n|•/).map(s => s.replace(/^[\s•\-]+/, '').trim()).filter(Boolean);
  }

  abrirModal(p: Produto): void {
    this.modalProduto = p;
    this.modalAberto = true;
    this.fecharSugestoes();
  }

  fecharModal(): void {
    this.modalAberto = false;
    this.modalProduto = null;
  }

  fecharSugestoes(): void {
    this.sugestoesAbertas = false;
    this.sugestoes = [];
  }

  @HostListener('document:keydown.escape')
  onEscape(): void {
    if (this.modalAberto) {
      this.fecharModal();
      return;
    }
    this.fecharSugestoes();
  }

  private isNatalino(p: Produto): boolean {
    const cat = (p?.categoria || '').toLowerCase();
    return cat.includes('natal');
  }

  private atualizarCategorias(): void {
    const set = new Set(this.produtos.map(p => (p.categoria || 'Outros').trim() || 'Outros'));
    this.categorias = Array.from(set).sort((a, b) => {
      const ia = this.ordemCategorias.indexOf(a);
      const ib = this.ordemCategorias.indexOf(b);
      if (ia === -1 && ib === -1) {
        return a.localeCompare(b, 'pt-BR');
      }
      if (ia === -1) {
        return 1;
      }
      if (ib === -1) {
        return -1;
      }
      return ia - ib;
    });
  }

  private atualizarSugestoes(): void {
    const termo = (this.pesquisa || '').trim().toLowerCase();
    if (termo.length < 1) {
      this.sugestoes = [];
      this.sugestoesAbertas = false;
      return;
    }
    this.sugestoes = this.produtos
      .filter(p => this.correspondeBusca(p, termo))
      .slice()
      .sort((a, b) => (a.descricao || '').localeCompare(b.descricao || '', 'pt-BR'))
      .slice(0, 8);
    this.sugestoesAbertas = this.sugestoes.length > 0;
  }

  private correspondeBusca(p: Produto, termo: string): boolean {
    const blob = [
      p.descricao, p.categoria, p.sabor, p.detalhes, p.codigoReferencia, p.tamanho
    ].map(x => (x || '').toLowerCase()).join(' ');
    return blob.includes(termo);
  }

  private montarSecoes(): void {
    const termo = (this.pesquisa || '').trim().toLowerCase();
    const filtrados = this.produtos.filter(p => {
      if (this.categoriaAtiva && (p.categoria || '') !== this.categoriaAtiva) {
        return false;
      }
      if (!termo) {
        return true;
      }
      return this.correspondeBusca(p, termo);
    });

    const porCategoria = new Map<string, Produto[]>();
    filtrados.forEach(p => {
      const cat = (p.categoria || 'Outros').trim() || 'Outros';
      if (!porCategoria.has(cat)) {
        porCategoria.set(cat, []);
      }
      porCategoria.get(cat).push(p);
    });

    const chaves = Array.from(porCategoria.keys()).sort((a, b) => {
      const ia = this.ordemCategorias.indexOf(a);
      const ib = this.ordemCategorias.indexOf(b);
      if (ia === -1 && ib === -1) {
        return a.localeCompare(b, 'pt-BR');
      }
      if (ia === -1) {
        return 1;
      }
      if (ib === -1) {
        return -1;
      }
      return ia - ib;
    });

    this.secoes = chaves.map(categoria => ({
      categoria,
      itens: this.ordenar(porCategoria.get(categoria) || [])
    }));
  }

  private ordenar(lista: Produto[]): Produto[] {
    const copy = lista.slice();
    copy.sort((a, b) => {
      switch (this.ordenacao) {
        case 'nome-desc':
          return (b.descricao || '').localeCompare(a.descricao || '', 'pt-BR');
        case 'preco-asc':
          return (+a.preco || 0) - (+b.preco || 0);
        case 'preco-desc':
          return (+b.preco || 0) - (+a.preco || 0);
        case 'codigo-asc': {
          const ca = (a.codigoReferencia || '').padStart(6, '0');
          const cb = (b.codigoReferencia || '').padStart(6, '0');
          return ca.localeCompare(cb, 'pt-BR')
            || (a.descricao || '').localeCompare(b.descricao || '', 'pt-BR');
        }
        case 'nome-asc':
        default:
          return (a.descricao || '').localeCompare(b.descricao || '', 'pt-BR');
      }
    });
    return copy;
  }

  private carregarMiniaturas(lista: Produto[], done?: () => void): void {
    const items = (lista || []).filter(item => !!item?.id);
    if (!items.length) {
      if (done) {
        done();
      }
      return;
    }

    const concurrency = 4;
    let index = 0;
    let active = 0;
    let finished = 0;

    const pump = () => {
      while (active < concurrency && index < items.length) {
        const item = items[index++];
        active += 1;
        if (!item.fotoUrl) {
          item.fotoUrl = null;
        }
        // Uma request por item (sem listarImagens prévio).
        this.produtoService.obterImagemPrincipal(item.id).subscribe({
          next: (blob: Blob) => {
            if (!blob || blob.size === 0 || (blob.type && !blob.type.startsWith('image/'))) {
              item.fotoUrl = null;
            } else {
              const objectUrl = URL.createObjectURL(blob);
              this.objectUrls.push(objectUrl);
              item.fotoUrl = this.sanitizer.bypassSecurityTrustUrl(objectUrl);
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
            item.fotoUrl = null;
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
