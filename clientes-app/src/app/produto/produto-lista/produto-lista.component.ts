import { Component, HostListener, OnDestroy, OnInit, TemplateRef } from '@angular/core';
import { DomSanitizer } from '@angular/platform-browser';
import { Router } from '@angular/router';
import { BsModalService, BsModalRef } from 'ngx-bootstrap/modal';
import { finalize } from 'rxjs/operators';
import { Produto } from '../produto';
import { ProdutoService } from '../../produto.service';
import { TotalProdutos } from '../totalProdutos';
import { Constants } from 'src/app/shared/constants';
import { Alert } from 'src/app/alert';
import { OrderFields } from 'src/app/order-fields';

type ModoVisualizacao = 'lista' | 'galeria';

@Component({
  selector: 'app-produto-lista',
  templateUrl: './produto-lista.component.html',
  styleUrls: ['./produto-lista.component.css']
})
export class ProdutoListaComponent implements OnInit, OnDestroy {

  produtos: Produto[] = [];
  produtoSelecionado: Produto;
  mensagemSucesso: string;
  mensagemErro: string;
  errors: string[];
  campoPesquisaDescricao: string = "";
  campoPesquisaCategoria: string = "";
  campoPesquisaSabor: string = "";
  campoPesquisaTamanho: string = "";
  /** '' | 'true' | 'false' — select nativo trabalha com string */
  campoPesquisaLancamento: string = "";
  /** Ordenação da listagem/galeria (client-side após a pesquisa). */
  ordenacaoAtual: string = "descricao";
  readonly categoriasFiltro = [
    'Pães', 'Salgados', 'Bolos', 'Doces', 'Bebidas', 'Folhados', 'Pizzas', 'Lanches',
    'Carnes Natalinas', 'Acompanhamentos Natalinos', 'Doces Natalinos',
    'Salgados Natalinos', 'Kits Natalinos'
  ];
  readonly tamanhosFiltro = ['UN', 'PCT', 'FATIA'];
  readonly opcoesOrdenacao = [
    { value: 'descricao', label: 'Nome (A-Z)' },
    { value: 'precoAsc', label: 'Preço (menor)' },
    { value: 'precoDesc', label: 'Preço (maior)' },
    { value: 'estoqueAsc', label: 'Estoque baixo' },
    { value: 'estoqueDesc', label: 'Estoque alto' }
  ];
  private objectUrls: string[] = [];
  config: any;
  collection = { count: 0, data: [] };
  configCustomPagination: any;
  configGaleriaPagination: any;
  collectionCustomPagination = { count: 0, data: [] };
  collectionCopy = { count: 0, data: [] };
  maxSize: number = 7;
  readonly itensPorPaginaLista = 4;
  readonly itensPorPaginaGaleria = 8;
  labels: any = {
    previousLabel: '<-Anterior',
    nextLabel: 'Próxima-->',
    screenReaderPaginationLabel: 'Paginação',
    screenReaderPageLabel: 'página',
    screenReaderCurrentLabel: `Você está na página`
  };
  totalProdutos: TotalProdutos;
  totalProdutosCadastrados: number;
  modalRef?: BsModalRef;
  idExclusaoProduto: number = 0;
  produtoZoom: Produto | null = null;
  modoVisualizacao: ModoVisualizacao = 'galeria';
  spotlightAberto = false;
  spotlightIndex = 0;
  galeriaAnimando = false;
  quantidadeEnriquecer = 10;
  enriquecendo = false;
  TimeOut = Constants.TIMEOUT2;
  listAlerts: Alert[] = [];
  headers: any;
  orderFields: OrderFields[] = [];
  imgAsc = "../assets/arrow-asc.png";
  imgDesc = "../assets/arrow-desc.png";
  loading = true;

  constructor(
    private produtoService: ProdutoService,
    private router: Router,
    private modalService: BsModalService,
    private sanitizer: DomSanitizer
  ) {
    this.totalProdutos = new TotalProdutos();
  }

  ngOnInit(): void {
    const { mensagem } = window.history.state;
    if (mensagem) {
      this.listAlerts.push({
        "msg": mensagem,
        "timeout": this.TimeOut,
        "type": "success"
      });
    }
    this.carregaProdutos();

    this.collectionCustomPagination = this.collection;
    this.config = {
      id: 'basicPaginate',
      itemsPerPage: 4,
      currentPage: 1,
      totalItems: this.collection.count
    };
    this.configCustomPagination = {
      id: 'customPaginate',
      itemsPerPage: this.itensPorPaginaLista,
      currentPage: 1,
      totalItems: this.collection.count
    };
    this.configGaleriaPagination = {
      id: 'galeriaPaginate',
      itemsPerPage: this.itensPorPaginaGaleria,
      currentPage: 1,
      totalItems: this.collection.count
    };

    // Campos fixos: a tabela pode não estar no DOM se o modo inicial for galeria.
    ['id', 'descricao', 'categoria', 'tamanho', 'preco', 'estoque'].forEach((field, index) => {
      this.orderFields.push({
        field,
        sortAsc: false,
        current: false,
        arrow: this.imgAsc,
        index
      });
    });
  }

  ngOnDestroy(): void {
    this.revogarObjectUrls();
  }

  compare = (
    v1: string | number | boolean | Date,
    v2: string | number | boolean | Date
  ) => (v1 < v2 ? -1 : v1 > v2 ? 1 : 0);

  onSort(column: string) {
    this.orderFields.forEach(o => o.current = false);
    const objIndex = this.orderFields.findIndex(obj => obj.field === column);
    const currentField = objIndex !== -1 ? this.orderFields[objIndex] : null;
    if (currentField) {
      currentField.sortAsc = !currentField.sortAsc;
    }
    if (column === '') {
      this.collectionCustomPagination = this.collectionCopy;
    } else {
      this.collectionCustomPagination.data = [...(this.collectionCopy.data || [])].sort((a, b) => {
        let res = this.compare(a[column], b[column]);
        const isAsc = currentField ? currentField.sortAsc : true;
        if (currentField) {
          currentField.current = true;
          currentField.arrow = isAsc ? this.imgAsc : this.imgDesc;
        }
        return isAsc ? res : -res;
      });
    }
  }

  openModal(template: TemplateRef<any>, id: number) {
    this.idExclusaoProduto = id;
    this.modalRef = this.modalService.show(template, { class: 'modal-sm' });
  }

  pesquisarFiltros() {
    if (this.configCustomPagination) {
      this.configCustomPagination.currentPage = 1;
    }
    if (this.configGaleriaPagination) {
      this.configGaleriaPagination.currentPage = 1;
    }
    this.fecharSpotlight();
    this.carregaProdutos();
  }

  onKeyUp() {
    this.pesquisarFiltros();
  }

  limparFiltros() {
    this.campoPesquisaDescricao = '';
    this.campoPesquisaCategoria = '';
    this.campoPesquisaSabor = '';
    this.campoPesquisaTamanho = '';
    this.campoPesquisaLancamento = '';
    this.ordenacaoAtual = 'descricao';
    this.pesquisarFiltros();
  }

  aplicarOrdenacao(): void {
    const data = [...(this.collectionCustomPagination?.data || [])];
    switch (this.ordenacaoAtual) {
      case 'precoAsc':
        data.sort((a, b) => this.compare(a.preco ?? 0, b.preco ?? 0));
        break;
      case 'precoDesc':
        data.sort((a, b) => this.compare(b.preco ?? 0, a.preco ?? 0));
        break;
      case 'estoqueAsc':
        data.sort((a, b) => this.compare(a.estoque ?? 0, b.estoque ?? 0));
        break;
      case 'estoqueDesc':
        data.sort((a, b) => this.compare(b.estoque ?? 0, a.estoque ?? 0));
        break;
      default:
        data.sort((a, b) => this.compare((a.descricao || '').toLowerCase(), (b.descricao || '').toLowerCase()));
        break;
    }
    this.collectionCustomPagination = {
      ...this.collectionCustomPagination,
      data
    };
    this.collectionCopy = { ...this.collectionCustomPagination };
    this.fecharSpotlight();
  }

  private filtroLancamentoValue(): boolean | null {
    if (this.campoPesquisaLancamento === 'true') {
      return true;
    }
    if (this.campoPesquisaLancamento === 'false') {
      return false;
    }
    return null;
  }

  pageChanged(event: number) {
    this.config.currentPage = event;
  }

  onPageChange(event: number) {
    this.configCustomPagination.currentPage = event;
  }

  onGaleriaPageChange(event: number) {
    this.configGaleriaPagination.currentPage = event;
    this.fecharSpotlight();
  }

  novoCadastro() {
    this.router.navigate(['/produto/form']);
  }

  enriquecerCardapio() {
    if (this.enriquecendo) {
      return;
    }
    this.enriquecendo = true;
    this.listAlerts = [];
    // atualizarImagens=false: só grava foto dos produtos NOVOS (evita travar regravando todos).
    this.produtoService.enriquecerCardapio(this.quantidadeEnriquecer, false)
      .pipe(finalize(() => this.enriquecendo = false))
      .subscribe({
        next: (resultado) => {
          this.listAlerts.push({
            msg: resultado?.mensagem || 'Cardápio atualizado.',
            timeout: this.TimeOut,
            type: resultado?.inseridos > 0 ? 'success' : 'info'
          });
          if (resultado?.inseridos > 0) {
            this.consultar();
          }
        },
        error: (errorResponse) => {
          const msg = errorResponse?.error?.message
            || errorResponse?.error?.mensagem
            || 'Não foi possível enriquecer o cardápio.';
          this.listAlerts.push({
            msg,
            timeout: this.TimeOut,
            type: 'danger'
          });
        }
      });
  }

  preparaDelecao(produto: Produto) {
    this.produtoSelecionado = produto;
  }

  deletarProduto(idProduto: number) {
    this.listAlerts = [];
    this.produtoService
      .deletar(idProduto)
      .subscribe(
        response => {
          this.listAlerts.push({
            msg: response?.mensagem || 'Registro excluído com sucesso.',
            timeout: this.TimeOut,
            type: 'success'
          });
          this.consultar();
        },
        errorResponse => {
          this.errors = errorResponse?.error?.errors;
          if (this.errors?.length) {
            this.errors.forEach((erro) => {
              this.listAlerts.push({
                msg: erro,
                timeout: this.TimeOut,
                type: 'danger'
              });
            });
          } else {
            this.listAlerts.push({
              msg: 'Ocorreu um erro ao deletar o registro.',
              timeout: this.TimeOut,
              type: 'danger'
            });
          }
        }
      );
  }

  confirm(): void {
    if (this.idExclusaoProduto === 0) {
      return;
    }
    this.deletarProduto(this.idExclusaoProduto);
    this.modalRef?.hide();
  }

  decline(): void {
    this.modalRef?.hide();
  }

  abrirZoom(template: TemplateRef<any>, produto: Produto): void {
    if (!produto?.fotoUrl) {
      return;
    }
    this.produtoZoom = produto;
    this.modalRef = this.modalService.show(template, {
      class: 'modal-dialog-centered produto-zoom-dialog',
      backdrop: true,
      keyboard: true
    });
  }

  fecharZoom(): void {
    this.modalRef?.hide();
    this.produtoZoom = null;
  }

  /** Itens da página atual da galeria (spotlight navega dentro da página). */
  get produtosGaleria(): Produto[] {
    const data = this.collectionCustomPagination?.data || [];
    const size = this.configGaleriaPagination?.itemsPerPage || this.itensPorPaginaGaleria;
    const page = this.configGaleriaPagination?.currentPage || 1;
    const start = (page - 1) * size;
    return data.slice(start, start + size);
  }

  get spotlightProduto(): Produto | null {
    return this.produtosGaleria[this.spotlightIndex] || null;
  }

  get podeSpotlightAnterior(): boolean {
    return this.spotlightIndex > 0;
  }

  get podeSpotlightProximo(): boolean {
    return this.spotlightIndex < this.produtosGaleria.length - 1;
  }

  definirModo(modo: ModoVisualizacao): void {
    if (this.modoVisualizacao === modo) {
      return;
    }
    this.modoVisualizacao = modo;
    this.fecharSpotlight();
    if (modo === 'galeria' && this.configGaleriaPagination) {
      this.configGaleriaPagination.currentPage = 1;
      this.configGaleriaPagination.totalItems = this.collectionCustomPagination?.count
        || this.collectionCustomPagination?.data?.length
        || 0;
    }
    if (modo === 'lista' && this.configCustomPagination) {
      this.configCustomPagination.currentPage = 1;
    }
  }

  abrirSpotlight(produto: Produto): void {
    const index = this.produtosGaleria.findIndex(p => p?.id === produto?.id);
    this.spotlightIndex = index >= 0 ? index : 0;
    this.spotlightAberto = true;
    this.galeriaAnimando = true;
    setTimeout(() => this.galeriaAnimando = false, 220);
  }

  fecharSpotlight(): void {
    this.spotlightAberto = false;
  }

  spotlightAnterior(): void {
    if (!this.podeSpotlightAnterior) {
      return;
    }
    this.spotlightIndex -= 1;
    this.pulseSpotlight();
  }

  spotlightProximo(): void {
    if (!this.podeSpotlightProximo) {
      return;
    }
    this.spotlightIndex += 1;
    this.pulseSpotlight();
  }

  irParaSpotlight(index: number): void {
    if (index < 0 || index >= this.produtosGaleria.length) {
      return;
    }
    this.spotlightIndex = index;
    this.pulseSpotlight();
  }

  private pulseSpotlight(): void {
    this.galeriaAnimando = true;
    setTimeout(() => this.galeriaAnimando = false, 180);
  }

  @HostListener('document:keydown', ['$event'])
  onDocumentKeydown(event: KeyboardEvent): void {
    if (!this.spotlightAberto) {
      return;
    }
    if (event.key === 'Escape') {
      this.fecharSpotlight();
      return;
    }
    if (event.key === 'ArrowLeft') {
      event.preventDefault();
      this.spotlightAnterior();
      return;
    }
    if (event.key === 'ArrowRight') {
      event.preventDefault();
      this.spotlightProximo();
    }
  }

  consultar() {
    this.carregaProdutos();
  }

  carregaProdutos(pagina = 0) {
    this.loading = true;
    this.produtoService
      .totalProdutos()
      .subscribe(resposta => {
        this.totalProdutos = resposta;
        this.totalProdutosCadastrados = (this.totalProdutos.totalProdutos == 0) ? 1 : this.totalProdutos.totalProdutos;
        this.produtoService.obterPesquisaPaginada(
          pagina,
          this.totalProdutosCadastrados,
          this.campoPesquisaDescricao.trim(),
          this.campoPesquisaCategoria.trim(),
          this.campoPesquisaSabor.trim(),
          this.campoPesquisaTamanho.trim(),
          this.filtroLancamentoValue()
        )
          .subscribe(response => {
            this.produtos = response.content;
            this.collection.data = this.produtos;
            this.collection.count = response.totalElements;
            this.collectionCopy = { ...this.collection };
            this.collectionCustomPagination = this.collection;
            this.aplicarOrdenacao();
            this.carregarMiniaturas(this.produtos);
          }).add(() => this.loading = false);
      }, () => this.loading = false);
  }

  carregarMiniaturas(produtos: Produto[]) {
    this.revogarObjectUrls();
    (produtos || []).forEach(produto => {
      if (!produto?.id) {
        return;
      }
      this.produtoService.obterImagemPrincipal(produto.id).subscribe({
        next: (blob: Blob) => {
          if (!blob || blob.size === 0) {
            produto.fotoUrl = null;
            return;
          }
          // Evita tratar JSON de erro (retornado como blob) como imagem.
          if (blob.type && !blob.type.startsWith('image/')) {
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

  private revogarObjectUrls(): void {
    this.objectUrls.forEach(url => URL.revokeObjectURL(url));
    this.objectUrls = [];
  }

  formatPreco(value: number): string {
    if (value == null) {
      return '';
    }
    return Number(value).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
  }

}
