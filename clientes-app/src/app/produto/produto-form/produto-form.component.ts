import { Component, ElementRef, OnDestroy, OnInit, ViewChild } from '@angular/core';
import { DomSanitizer, SafeUrl } from '@angular/platform-browser';
import { ActivatedRoute, Params, Router } from '@angular/router';
import { Observable } from 'rxjs';
import { Produto } from '../produto';
import { ProdutoImagem } from '../produtoImagem';
import { ProdutoService } from '../../produto.service';
import { Constants } from 'src/app/shared/constants';
import { Alert } from 'src/app/alert';
import { STATUS_PRODUTO_OPCOES, StatusProduto } from '../status-produto';
import { FOTO_ACCEPT_ATTR, filtrarArquivosFoto } from 'src/app/shared/utils/foto-upload.util';

interface PendingPreview {
  file: File;
  url: SafeUrl;
  rawUrl: string;
}

@Component({
  selector: 'app-produto-form',
  templateUrl: './produto-form.component.html',
  styleUrls: ['./produto-form.component.css']
})
export class ProdutoFormComponent implements OnInit, OnDestroy {

  produto: Produto;
  success: boolean = false;
  errors: string[] = [];
  id: number;
  TimeOut = Constants.TIMEOUT;
  listAlerts: Alert[] = [];
  imagens: ProdutoImagem[] = [];
  pendingFiles: File[] = [];
  pendingPreviews: PendingPreview[] = [];
  previewPrincipal: SafeUrl | string | null = null;
  lightboxUrl: SafeUrl | string | null = null;
  readonly fotoNotFound = Constants.fotoNotFound;
  readonly categoriasSugestao = [
    'Pães', 'Salgados', 'Bolos', 'Doces', 'Bebidas', 'Folhados', 'Pizzas', 'Lanches',
    'Carnes Natalinas', 'Acompanhamentos Natalinos', 'Doces Natalinos',
    'Salgados Natalinos', 'Kits Natalinos'
  ];
  readonly tamanhosSugestao = ['UN', 'PCT', 'FATIA', 'KG', 'KIT', 'P', 'G'];
  readonly statusOpcoes = STATUS_PRODUTO_OPCOES;
  /** Limite por imagem (5 MB) — alinhado ao backend. */
  readonly tamanhoMaximoBytes = 5 * 1024 * 1024;
  readonly fotoAccept = FOTO_ACCEPT_ATTR;
  dropAtivo = false;
  modalFotoInvalida = false;
  problemasFoto: string[] = [];
  /** Formulário aberto a partir de /natalinos — volta para lá ao salvar/voltar. */
  private origemNatalinos = false;
  @ViewChild('inputFile') inputFile: ElementRef;
  private objectUrls: string[] = [];
  private lastSelectedNames = '';

  constructor(
    private service: ProdutoService,
    private router: Router,
    private activatedRoute: ActivatedRoute,
    private sanitizer: DomSanitizer
  ) {
    this.produto = new Produto();
    this.produto.descricao = "";
    this.produto.categoria = "";
    this.produto.tamanho = "";
    this.produto.sabor = "";
    this.produto.estoque = 0;
    this.produto.lancamento = false;
    this.produto.favorito = false;
    this.produto.gourmet = false;
    this.produto.sobremesaEspecial = false;
    this.produto.status = 'DISPONIVEL';
    this.produto.dataEstreia = null;
  }

  get exigeDataEstreia(): boolean {
    return this.produto?.status === 'ESTREIA';
  }

  onStatusChange(status: StatusProduto): void {
    this.produto.status = status;
    if (status !== 'ESTREIA') {
      this.produto.dataEstreia = null;
    }
  }

  /** Converte ISO da API para valor de input datetime-local. */
  get dataEstreiaLocal(): string {
    if (!this.produto?.dataEstreia) {
      return '';
    }
    const d = new Date(this.produto.dataEstreia);
    if (!Number.isFinite(d.getTime())) {
      return '';
    }
    const pad = (n: number) => String(n).padStart(2, '0');
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`;
  }

  set dataEstreiaLocal(value: string) {
    this.produto.dataEstreia = value ? new Date(value).toISOString() : null;
  }

  ngOnInit(): void {
    const query = this.activatedRoute.snapshot.queryParamMap;
    const categoriaQuery = query.get('categoria');
    this.origemNatalinos = query.get('origem') === 'natalinos';

    let params: Observable<Params> = this.activatedRoute.params;
    params.subscribe(urlParams => {
      this.id = urlParams['id'];
      if (this.id) {
        this.service
          .obterPorId(this.id)
          .subscribe(
            response => {
              this.produto = response;
              this.produto.lancamento = !!response.lancamento;
              this.produto.favorito = !!response.favorito;
              this.produto.gourmet = !!response.gourmet;
              this.produto.sobremesaEspecial = !!response.sobremesaEspecial;
              this.produto.status = response.status || 'DISPONIVEL';
              this.carregarGaleria();
            },
            errorResponse => this.produto = new Produto()
          );
      } else if (categoriaQuery) {
        this.produto.categoria = categoriaQuery;
      }
    });
  }

  ngOnDestroy(): void {
    this.objectUrls.forEach(url => URL.revokeObjectURL(url));
  }

  voltarParaListagem() {
    if (this.origemNatalinos) {
      this.router.navigate(['/natalinos']);
      return;
    }
    this.router.navigate(['/produto/lista']);
  }

  private navegarAposSalvar(mensagem: string): void {
    if (this.origemNatalinos) {
      this.router.navigate(['/natalinos'], { state: { mensagem } });
      return;
    }
    this.router.navigate(['/produto/lista'], { state: { mensagem } });
  }

  onSubmit() {
    this.listAlerts = [];
    if (this.produto.status === 'ESTREIA' && !this.produto.dataEstreia) {
      this.listAlerts = [{
        type: 'danger',
        msg: 'Informe a data e hora da estreia.',
        timeout: this.TimeOut
      }];
      return;
    }
    this.success = true;
    const payload = this.buildPayload();

    if (this.id) {
      this.service
        .atualizar(payload)
        .subscribe(response => {
          this.success = true;
          this.errors = null;
          this.enviarPendentes(this.id, () => {
            this.navegarAposSalvar(response.mensagem || 'Produto atualizado com sucesso.');
          });
        }, errorResponse => this.handleError(errorResponse, 'Erro ao atualizar produto.'));
    } else {
      this.service
        .salvar(payload)
        .subscribe(response => {
          this.success = true;
          this.errors = null;
          const novoId = response.id;
          this.enviarPendentes(novoId, () => {
            this.navegarAposSalvar(response.infoResponseDTO?.mensagem || 'Produto criado com sucesso.');
          });
        }, errorResponse => this.handleError(errorResponse, 'Erro ao salvar produto.'));
    }
  }

  apagar() {
    this.produto.descricao = "";
    this.produto.categoria = "";
    this.produto.tamanho = "";
    this.produto.sabor = "";
    this.produto.preco = null;
    this.produto.estoque = 0;
    this.produto.lancamento = false;
    this.produto.favorito = false;
    this.produto.gourmet = false;
    this.produto.sobremesaEspecial = false;
    this.produto.status = 'DISPONIVEL';
    this.produto.dataEstreia = null;
    this.limparPendentes();
    this.lastSelectedNames = '';
    if (!this.id) {
      this.previewPrincipal = null;
    }
  }

  selectFiles(event: any) {
    const files: FileList = event?.target?.files;
    if (this.inputFile?.nativeElement) {
      this.inputFile.nativeElement.value = '';
    }
    this.aplicarArquivosFoto(files);
  }

  onDragOver(event: DragEvent): void {
    event.preventDefault();
    event.stopPropagation();
    this.dropAtivo = true;
  }

  onDragLeave(event: DragEvent): void {
    event.preventDefault();
    event.stopPropagation();
    this.dropAtivo = false;
  }

  onDropFoto(event: DragEvent): void {
    event.preventDefault();
    event.stopPropagation();
    this.dropAtivo = false;
    this.aplicarArquivosFoto(event.dataTransfer?.files);
  }

  fecharModalFoto(): void {
    this.modalFotoInvalida = false;
  }

  private aplicarArquivosFoto(files: FileList | File[] | null | undefined): void {
    const { aceitos, problemas } = filtrarArquivosFoto(files);
    if (problemas.length) {
      this.problemasFoto = problemas;
      this.modalFotoInvalida = true;
    }
    if (!aceitos.length) {
      return;
    }
    this.lastSelectedNames = aceitos.map(f => f.name).join(', ');
    this.pendingFiles.push(...aceitos);
    this.adicionarPreviewsPendentes(aceitos);
    if (this.id) {
      this.enviarPendentes(this.id, () => {
        this.limparPendentes();
        this.carregarGaleria();
      });
    }
  }

  getSelectedFileName(): string {
    if (this.pendingPreviews.length) {
      return `${this.pendingPreviews.length} arquivo(s) selecionado(s)`;
    }
    return this.lastSelectedNames || 'Nenhum arquivo selecionado';
  }

  removerPendente(index: number) {
    const item = this.pendingPreviews[index];
    if (!item) {
      return;
    }
    URL.revokeObjectURL(item.rawUrl);
    this.objectUrls = this.objectUrls.filter(u => u !== item.rawUrl);
    this.pendingPreviews.splice(index, 1);
    this.pendingFiles = this.pendingPreviews.map(p => p.file);
    this.atualizarPreviewPrincipal();
  }

  abrirPreviewLocal(url: SafeUrl | string) {
    if (!url) {
      return;
    }
    this.lightboxUrl = url;
  }

  fecharPreview() {
    this.lightboxUrl = null;
  }

  onFotoPrincipalClick(inputFile: HTMLInputElement): void {
    if (this.previewPrincipal) {
      this.abrirPreviewLocal(this.previewPrincipal);
      return;
    }
    inputFile?.click();
  }

  carregarGaleria() {
    if (!this.id) {
      return;
    }
    this.service.listarImagens(this.id).subscribe({
      next: (imagens) => {
        this.imagens = imagens || [];
        this.imagens.forEach(img => this.carregarPreview(img));
      },
      error: () => this.imagens = []
    });
  }

  carregarPreview(imagem: ProdutoImagem) {
    this.service.obterImagem(this.id, imagem.id).subscribe({
      next: (blob) => {
        if (!blob || blob.size === 0 || (blob.type && !blob.type.startsWith('image/'))) {
          return;
        }
        const url = URL.createObjectURL(blob);
        this.objectUrls.push(url);
        imagem.previewUrl = this.sanitizer.bypassSecurityTrustUrl(url);
        if (imagem.principal || !this.previewPrincipal) {
          this.previewPrincipal = imagem.previewUrl;
        }
      }
    });
  }

  tornarPrincipal(imagem: ProdutoImagem) {
    this.service.definirImagemPrincipal(this.id, imagem.id).subscribe({
      next: (response) => {
        this.listAlerts.push({
          msg: response.mensagem || 'Imagem principal atualizada.',
          timeout: this.TimeOut,
          type: 'success'
        });
        this.carregarGaleria();
      },
      error: (errorResponse) => this.handleError(errorResponse, 'Erro ao definir imagem principal.')
    });
  }

  removerImagem(imagem: ProdutoImagem) {
    this.service.deletarImagem(this.id, imagem.id).subscribe({
      next: (response) => {
        this.listAlerts.push({
          msg: response.mensagem || 'Imagem removida.',
          timeout: this.TimeOut,
          type: 'success'
        });
        if (imagem.principal) {
          this.previewPrincipal = null;
        }
        this.carregarGaleria();
      },
      error: (errorResponse) => this.handleError(errorResponse, 'Erro ao remover imagem.')
    });
  }

  private adicionarPreviewsPendentes(files: File[]) {
    files.forEach(file => {
      const rawUrl = URL.createObjectURL(file);
      this.objectUrls.push(rawUrl);
      this.pendingPreviews.push({
        file,
        rawUrl,
        url: this.sanitizer.bypassSecurityTrustUrl(rawUrl)
      });
    });
    this.atualizarPreviewPrincipal();
  }

  private atualizarPreviewPrincipal() {
    if (this.pendingPreviews.length) {
      this.previewPrincipal = this.pendingPreviews[0].url;
      return;
    }
    const principal = this.imagens?.find(i => i.principal && i.previewUrl)
      || this.imagens?.find(i => i.previewUrl);
    this.previewPrincipal = principal?.previewUrl || null;
  }

  private limparPendentes() {
    this.pendingPreviews.forEach(p => {
      URL.revokeObjectURL(p.rawUrl);
      this.objectUrls = this.objectUrls.filter(u => u !== p.rawUrl);
    });
    this.pendingPreviews = [];
    this.pendingFiles = [];
  }

  private enviarPendentes(produtoId: number, done: () => void) {
    if (!this.pendingFiles.length) {
      done();
      return;
    }
    const files = [...this.pendingFiles];
    this.pendingFiles = [];
    let remaining = files.length;
    files.forEach((file, index) => {
      this.service.uploadImagem(produtoId, file, index === 0).subscribe({
        next: () => {
          remaining--;
          if (remaining === 0) {
            done();
          }
        },
        error: (errorResponse) => {
          remaining--;
          this.handleError(errorResponse, 'Erro ao enviar imagem.');
          if (remaining === 0) {
            done();
          }
        }
      });
    });
  }

  private handleError(errorResponse: any, fallback: string) {
    this.success = false;
    this.errors = errorResponse.error?.errors;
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
        msg: errorResponse.error?.message || fallback,
        timeout: this.TimeOut,
        type: 'danger'
      });
    }
  }

  private buildPayload(): Produto {
    const status: StatusProduto = this.produto.status || 'DISPONIVEL';
    return {
      ...this.produto,
      estoque: this.produto.estoque == null ? 0 : Number(this.produto.estoque),
      preco: this.produto.preco == null ? null : Number(this.produto.preco),
      lancamento: !!this.produto.lancamento,
      favorito: !!this.produto.favorito,
      gourmet: !!this.produto.gourmet,
      sobremesaEspecial: !!this.produto.sobremesaEspecial,
      status,
      dataEstreia: status === 'ESTREIA' ? (this.produto.dataEstreia || null) : null
    } as Produto;
  }

}
