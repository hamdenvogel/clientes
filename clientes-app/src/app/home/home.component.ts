import { ProdutoService } from './../produto.service';
import { TotalProdutos } from './../produto/totalProdutos';
import { Produto } from './../produto/produto';
import { PrestadorService } from './../prestador.service';
import { InfoService } from './../info.service';
import { TotalUsuarios } from './../clientes/totalUsuarios';
import { UsuariosService } from './../usuarios.service';
import { TotalServicos } from './../clientes/totalServicos';
import { Component, OnDestroy, OnInit } from '@angular/core';
import { DomSanitizer } from '@angular/platform-browser';
import { ClientesService } from '../clientes.service';
import { TotalClientes } from '../clientes/totalClientes';
import { ServicoPrestadoService } from '../servico-prestado.service';
import { TotalPrestadores } from '../prestador/totalPrestadores';
import { PratoDoDia } from '../prato-do-dia/prato-do-dia';
import { PratoDoDiaService } from '../prato-do-dia.service';
import { DestaqueDoDia } from '../destaque-do-dia/destaque-do-dia';
import { DestaqueDoDiaService } from '../destaque-do-dia.service';
import { EncomendaService } from '../encomenda.service';
import { CobrancaService } from '../cobranca.service';

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.css']
})
export class HomeComponent implements OnInit, OnDestroy {
  totalClientes: TotalClientes;
  totalClientesCadastrados: number;
  totalServicos: TotalServicos;
  totalServicosCadastrados: number;
  totalUsuarios: TotalUsuarios;
  totalUsuariosCadastrados: number;
  totalPrestadores: TotalPrestadores;
  totalPrestadoresCadastrados: number;
  totalProdutos: TotalProdutos;
  totalProdutosCadastrados: number;
  lancamentosDestaque: Produto[] = [];
  carregandoLancamentos = false;
  pratoHoje: PratoDoDia = null;
  destaquesHoje: DestaqueDoDia[] = [];
  favoritosHome: Produto[] = [];
  totalEncomendas = 0;
  encomendasEmAndamento = 0;
  encomendasFechadas = 0;
  cobrancasPendentes = 0;
  cobrancasPagas = 0;
  valorEncomendas = 0;
  carregandoEncomendas = false;
  nameApp: string;
  versionApp: string;
  authorApp: string;
  private objectUrls: string[] = [];

  constructor(
    private clienteService: ClientesService,
    private servicosPrestadosService: ServicoPrestadoService,
    private usuarioService: UsuariosService,
    private infoService: InfoService,
    private prestadorService: PrestadorService,
    private produtoService: ProdutoService,
    private pratoDoDiaService: PratoDoDiaService,
    private destaqueDoDiaService: DestaqueDoDiaService,
    private encomendaService: EncomendaService,
    private cobrancaService: CobrancaService,
    private sanitizer: DomSanitizer
  ) {
    this.totalClientes = new TotalClientes();
    this.totalServicos = new TotalServicos();
    this.totalUsuarios = new TotalUsuarios();
    this.totalPrestadores = new TotalPrestadores();
    this.totalProdutos = new TotalProdutos();
  }

  ngOnInit(): void {
    this.clienteService
      .totalClientes()
      .subscribe(resposta => {
        this.totalClientes = resposta;
        this.totalClientesCadastrados = this.totalClientes.totalClientes;
      });

    this.servicosPrestadosService
      .totalServicos()
      .subscribe(resposta => {
        this.totalServicos = resposta;
        this.totalServicosCadastrados = this.totalServicos.totalServicos;
      });

    this.usuarioService
      .totalUsuarios()
      .subscribe(resposta => {
        this.totalUsuarios = resposta;
        this.totalUsuariosCadastrados = this.totalUsuarios.totalUsuarios;
      });

    this.prestadorService
      .totalPrestadores()
      .subscribe(resposta => {
        this.totalPrestadores = resposta;
        this.totalPrestadoresCadastrados = this.totalPrestadores.totalPrestadores;
      });

    this.produtoService
      .totalProdutos()
      .subscribe(resposta => {
        this.totalProdutos = resposta;
        this.totalProdutosCadastrados = this.totalProdutos.totalProdutos;
      });

    this.infoService
      .getInfo()
      .subscribe(resposta => {
        this.nameApp = resposta.nameApp;
        this.versionApp = resposta.versionApp;
        this.authorApp = resposta.authorApp;
      });

    this.carregarLancamentosDestaque();
    this.carregarPratoHoje();
    this.carregarDestaquesHoje();
    this.carregarFavoritosHome();
    this.carregarEncomendas();
  }

  ngOnDestroy(): void {
    this.objectUrls.forEach(url => URL.revokeObjectURL(url));
  }

  formatPreco(value: number): string {
    if (value == null) {
      return '';
    }
    return Number(value).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
  }

  private carregarEncomendas(): void {
    this.carregandoEncomendas = true;
    this.encomendaService.obterTodos().subscribe({
      next: (lista) => {
        const encomendas = lista || [];
        this.totalEncomendas = encomendas.length;
        this.encomendasEmAndamento = encomendas.filter(e =>
          e.status !== 'ENTREGUE' && e.status !== 'CANCELADA' && e.status !== 'FECHADA'
        ).length;
        this.encomendasFechadas = encomendas.filter(e => e.status === 'FECHADA').length;
        this.valorEncomendas = encomendas.reduce((acc, e) => acc + Number(e.total || 0), 0);
        this.carregandoEncomendas = false;
        this.carregarCobrancasResumo();
      },
      error: () => {
        this.totalEncomendas = 0;
        this.encomendasEmAndamento = 0;
        this.encomendasFechadas = 0;
        this.valorEncomendas = 0;
        this.carregandoEncomendas = false;
      }
    });
  }

  private carregarCobrancasResumo(): void {
    this.cobrancaService.obterTodos().subscribe({
      next: (lista) => {
        const cobrancas = lista || [];
        this.cobrancasPendentes = cobrancas.filter(c => c.status === 'PENDENTE').length;
        this.cobrancasPagas = cobrancas.filter(c => c.status === 'PAGA').length;
      },
      error: () => {
        this.cobrancasPendentes = 0;
        this.cobrancasPagas = 0;
      }
    });
  }

  private carregarPratoHoje(): void {
    this.pratoHoje = null;
    this.pratoDoDiaService.obterDeHoje().subscribe({
      next: (prato) => {
        this.pratoHoje = { ...prato, fotoUrl: null };
        if (prato?.produtoId) {
          this.carregarFotoPrato(this.pratoHoje);
        }
      },
      error: () => this.pratoHoje = null
    });
  }

  private carregarFotoPrato(prato: PratoDoDia): void {
    const produtoIdEsperado = +prato.produtoId;
    this.produtoService.obterImagemPrincipal(produtoIdEsperado).subscribe({
      next: (blob: Blob) => {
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

  private carregarLancamentosDestaque(): void {
    this.carregandoLancamentos = true;
    this.produtoService.obterPesquisaPaginada(0, 8, '', '', '', '', true).subscribe({
      next: (response) => {
        this.lancamentosDestaque = (response?.content || []).slice(0, 8);
        this.carregarMiniaturas(this.lancamentosDestaque);
        this.carregandoLancamentos = false;
      },
      error: () => {
        this.lancamentosDestaque = [];
        this.carregandoLancamentos = false;
      }
    });
  }

  private carregarDestaquesHoje(): void {
    this.destaqueDoDiaService.obterDeHoje().subscribe({
      next: (lista) => {
        this.destaquesHoje = lista || [];
        (this.destaquesHoje || []).forEach(item => {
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
      },
      error: () => this.destaquesHoje = []
    });
  }

  private carregarFavoritosHome(): void {
    this.produtoService.obterTodos().subscribe({
      next: (lista) => {
        this.favoritosHome = (lista || []).filter(p => !!p.favorito).slice(0, 6);
        this.carregarMiniaturas(this.favoritosHome);
      },
      error: () => this.favoritosHome = []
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
        error: () => {
          produto.fotoUrl = null;
        }
      });
    });
  }
}
