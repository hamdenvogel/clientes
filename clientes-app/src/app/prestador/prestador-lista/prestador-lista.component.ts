import { PrestadorService } from './../../prestador.service';
import { Component, HostListener, OnDestroy, OnInit, TemplateRef } from '@angular/core';
import { DomSanitizer } from '@angular/platform-browser';
import { Router } from '@angular/router';
import { BsModalService, BsModalRef } from 'ngx-bootstrap/modal';
import { Prestador } from '../prestador';
import { TotalPrestadores } from '../totalPrestadores';
import { Constants } from 'src/app/shared/constants';
import { Alert } from 'src/app/alert';
import { OrderFields } from 'src/app/order-fields';
import { MaskUtil } from 'src/app/shared/utils/mask.util';


@Component({
  selector: 'app-prestador-lista',
  templateUrl: './prestador-lista.component.html',
  styleUrls: ['./prestador-lista.component.css']
})
export class PrestadorListaComponent implements OnInit, OnDestroy {

  prestadores: Prestador[] = [];
  prestadorSelecionado: Prestador;
  mensagemSucesso: string;
  mensagemErro: string;
  errors: string[];
  campoPesquisa: string = "";
  config: any;
  collection = { count: 0, data: [] };
  configCustomPagination: any;
  collectionCustomPagination = { count: 0, data: [] };
  collectionCopy = { count: 0, data: [] };
  maxSize: number = 7;
  labels: any = {
    previousLabel: '<-Anterior',
    nextLabel: 'Pr�xima-->',
    screenReaderPaginationLabel: 'Pagina��o',
    screenReaderPageLabel: 'p�gina',
    screenReaderCurrentLabel: `Voce est� na p�gina`
  };
  totalPrestadores: TotalPrestadores;
  totalPrestadoresCadastrados: number;
  modalRef?: BsModalRef;
  idExclusaoPrestador: number = 0;
  TimeOut = Constants.TIMEOUT2;
  TimeOut3 = Constants.TIMEOUT3;
  listAlerts: Alert[] = [];
  headers: any;
  orderFields: OrderFields[] = [];
  imgAsc = "../assets/arrow-asc.png";
  imgDesc = "../assets/arrow-desc.png";
  listAlertsReport: Alert[] = [];
  dtInicioConsulta = "";
  dtFimConsulta = "";
  loading = true;
  modalDetalheAberto = false;
  prestadorDetalhe: Prestador = null;
  carregandoDetalhe = false;
  private objectUrls: string[] = [];

  constructor(
    private prestadorService: PrestadorService,
    private router: Router,
    private modalService: BsModalService,
    private sanitizer: DomSanitizer
  ) {
    this.totalPrestadores = new TotalPrestadores();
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
  this.carregaPrestadores();

  this.collectionCustomPagination = this.collection;
  this.config = {
    id: 'basicPaginate',
    itemsPerPage: 4,
    currentPage: 1,
    totalItems: this.collection.count
  };
  this.configCustomPagination = {
    id: 'customPaginate',
    itemsPerPage: 4,
    currentPage: 1,
    totalItems: this.collection.count
  };
  let strProximo_Windows1252 = "Próxima-->";
    this.labels.nextLabel = strProximo_Windows1252;
    let strPaginacao_Windows1252 = "Paginação";
    this.labels.screenReaderPaginationLabel = strPaginacao_Windows1252;
    let strPagina_Windows1252 = "Página";
    this.labels.screenReaderPageLabel = strPagina_Windows1252;
    let strPaginaAtual_Windows1252 = "Você está na página";
    this.labels.screenReaderCurrentLabel = strPaginaAtual_Windows1252;

    // A tabela só entra no DOM depois do loading; não depender de querySelector.
    ['nome', 'cpf', 'data'].forEach((field, index) => {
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
  this.liberarObjectUrls();
}

compare = (
  v1: string | number | boolean | Date,
  v2: string | number | boolean | Date
) => (v1 < v2 ? -1 : v1 > v2 ? 1 : 0);

onSort(column: string) {
  console.log('onSort column ' + column);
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

pesquisarNome(){
  /*
  this.collectionCustomPagination = {...this.collectionCopy};

  if ( this.campoPesquisa.trim() == "") {
    this.collectionCustomPagination = {...this.collectionCopy};
  }
  else {
    var dataPesquisa = this.collectionCustomPagination.data.filter
      (x => x.nome.toLowerCase().includes(this.campoPesquisa.toLowerCase()));
    this.collectionCustomPagination.data = dataPesquisa;
  } */
  this.consultar();
}

onKeyUp(evento: KeyboardEvent){
  //console.log('onKeyUp ' + (<HTMLInputElement>evento.target).value);
  this.pesquisarNome();
}

onChange(event: any) {
  //console.log('onChange ' + event.target.value);
}

pageChanged(event) {
  this.config.currentPage = event;
}

onPageChange(event) {
  this.configCustomPagination.currentPage = event;
}

novoCadastro(){
  this.router.navigate(['/prestador/form'])
}

preparaDelecao(prestador: Prestador){
  this.prestadorSelecionado = prestador;
}

teste() {
  console.log('teste');
}

deletarPrestador(idPrestador: number){
  this.listAlerts = [];
  this.prestadorService
    .deletar(idPrestador)
    .subscribe(
      response => {
        this.listAlerts.push({
          msg: response?.mensagem || 'Prestador deletado com sucesso!',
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
            msg: 'Ocorreu um erro ao deletar o prestador.',
            timeout: this.TimeOut,
            type: 'danger'
          });
        }
      }
    )
}

ok(): void {
  this.modalRef?.hide();
}

confirm(): void {
  if (this.idExclusaoPrestador == 0) { return };
  this.listAlerts = [];

  const executarExclusaoPrestador = () => {
    this.prestadorService
      .deletar(this.idExclusaoPrestador)
      .subscribe(
        response => {
          this.listAlerts.push({
            msg: response?.mensagem || 'Prestador deletado com sucesso!',
            timeout: this.TimeOut,
            type: 'success'
          });
          this.errors = null;
          this.consultar();
        },
         errorResponse => {
          this.errors = errorResponse.error.errors;
            this.errors.forEach((erro) => {
              this.listAlerts.push({
                msg: erro,
                timeout: this.TimeOut,
                type: 'danger'
              });
            });
        }
      );
  };

  this.prestadorService
    .deletarFoto(this.idExclusaoPrestador)
    .subscribe({
      next: () => executarExclusaoPrestador(),
      error: () => executarExclusaoPrestador()
    });

  this.modalRef?.hide();
}

decline(): void {
  this.modalRef?.hide();
}

gerarRelatorio(dataInicio: string, dataFim: string) {
  this.prestadorService.obterRelatorio3(dataInicio, dataFim)
    .subscribe((blob: Blob) => {
      window.console.log('report is downloaded');
      const fileName = "relatório-prestadores.pdf";
          let link = document.createElement("a");
          if (link.download !== undefined)
          {
              let url = URL.createObjectURL(blob);
              link.setAttribute("href", url);
              link.setAttribute("download", fileName);
              link.style.visibility = 'hidden';
              document.body.appendChild(link);
              link.click();
              document.body.removeChild(link);
              window.open(url, '_blank');
          }
          else
          {
              //html5 download not supported
          }
        });
}

pesquisar(): void {
  window.console.log('dtInicioConsulta ' + this.dtInicioConsulta);
  window.console.log('dtFimConsulta ' + this.dtFimConsulta);
  let dtInicio, dtFim;
  if (this.dtInicioConsulta === "" || this.dtInicioConsulta === undefined ||
      this.dtFimConsulta === "" || this.dtFimConsulta === undefined) {
        this.listAlertsReport.push({
          "msg": "Data Inválida",
          "timeout": this.TimeOut3,
          "type": "danger"
        });
  } else
  {
      dtInicio = new Date(this.dtInicioConsulta).toISOString().split('T')[0];
      const anoDtInicio = dtInicio.split("-")[0];
      const mesDtInicio = dtInicio.split("-")[1];
      const diaDtInicio = dtInicio.split("-")[2];
      const dtInicioStr = diaDtInicio + "/" + mesDtInicio + "/" + anoDtInicio;

      dtFim = new Date(this.dtFimConsulta).toISOString().split('T')[0];
      const anoDtFim = dtFim.split("-")[0];
      const mesDtFim = dtFim.split("-")[1];
      const diaDtFim = dtFim.split("-")[2];
      const dtFimStr = diaDtFim + "/" + mesDtFim + "/" + anoDtFim;

      window.console.log('dtInicio ' + dtInicio + ' dtFim ' + dtFim);

      if (dtInicio > dtFim) {
        this.listAlertsReport.push({
          "msg": "Data Inicial não pode ser maior que a Data Final",
          "timeout": this.TimeOut3,
          "type": "danger"
        });
      }
      else {
        this.gerarRelatorio(dtInicioStr, dtFimStr);
      }
  }
}

limparPesquisa(): void {
  this.dtInicioConsulta = "";
  this.dtFimConsulta = "";
}

consultar(){
  this.carregaPrestadores();
}

formatCpf(value: string): string {
  return MaskUtil.applyCpf(value);
}

inicialPrestador(nome: string): string {
  return ((nome || '?').trim().charAt(0) || '?').toUpperCase();
}

abrirDetalhe(item: Prestador): void {
  if (!item?.id) {
    return;
  }
  this.modalDetalheAberto = true;
  this.carregandoDetalhe = true;
  this.prestadorDetalhe = { ...item };
  this.prestadorService.obterPorId(item.id).subscribe({
    next: (p) => {
      this.prestadorDetalhe = {
        ...p,
        fotoUrl: item.fotoUrl || p.fotoUrl
      };
      if (!this.prestadorDetalhe.fotoUrl) {
        this.carregarFotoDetalhe(this.prestadorDetalhe);
      }
      this.carregandoDetalhe = false;
    },
    error: () => {
      this.carregandoDetalhe = false;
    }
  });
}

@HostListener('document:keydown.escape')
onEscapeDetalhe(): void {
  if (this.modalDetalheAberto) {
    this.fecharDetalhe();
  }
}

fecharDetalhe(): void {
  this.modalDetalheAberto = false;
  this.prestadorDetalhe = null;
  this.carregandoDetalhe = false;
}

editarDoDetalhe(): void {
  if (!this.prestadorDetalhe?.id) {
    return;
  }
  const id = this.prestadorDetalhe.id;
  this.fecharDetalhe();
  this.router.navigate(['/prestador/form', id]);
}

nomeProfissao(p: Prestador): string {
  return p?.profissao?.descricao || '—';
}

private carregarFotoDetalhe(prestador: Prestador): void {
  if (!prestador?.id) {
    return;
  }
  this.prestadorService.obterFoto(prestador.id).subscribe({
    next: (blob) => {
      if (!blob || blob.size === 0) {
        prestador.fotoUrl = null;
        return;
      }
      const objectUrl = URL.createObjectURL(blob);
      this.objectUrls.push(objectUrl);
      prestador.fotoUrl = this.sanitizer.bypassSecurityTrustUrl(objectUrl);
    },
    error: () => {
      prestador.fotoUrl = null;
    }
  });
}

private liberarObjectUrls(): void {
  this.objectUrls.forEach(url => URL.revokeObjectURL(url));
  this.objectUrls = [];
}

carregaPrestadores( pagina = 0){
  this.loading = true;
  this.prestadorService
    .totalPrestadores()
    .subscribe(resposta => {
      this.totalPrestadores = resposta;
      this.totalPrestadoresCadastrados = (this.totalPrestadores.totalPrestadores == 0) ? 1 :  this.totalPrestadores.totalPrestadores;
      this.prestadorService.obterPesquisaPaginada(pagina,  this.totalPrestadoresCadastrados, this.campoPesquisa.trim())
      .subscribe(response => {
        this.prestadores = response.content;
        this.collection.data = this.prestadores;
        this.collection.count = response.totalElements;
        this.collectionCopy = {...this.collection};
        //this.pagina = response.number;
       }).add(() => {
        for (let i = 0; i < this.collectionCopy.data.length; i++) {
          let dataCadastro = this.collectionCopy.data[i].dataCadastro;
          const [dia, mes, ano] = dataCadastro.split('/');
          const date = new Date(+ano, +mes - 1, +dia);
          console.log(date);
          this.collectionCopy.data[i].data = date;
        }
      }).add(() => this.onSort('nome'))
      .add(() => {
        this.carregarFotos(this.collectionCustomPagination?.data || this.prestadores || []);
        this.loading = false;
      });
    });
}

private carregarFotos(lista: Prestador[]): void {
  this.liberarObjectUrls();
  (lista || []).forEach(prestador => {
    if (!prestador?.id) {
      return;
    }
    prestador.fotoUrl = undefined;
    this.prestadorService.obterFoto(prestador.id).subscribe({
      next: (blob) => {
        if (!blob || blob.size === 0) {
          prestador.fotoUrl = null;
          return;
        }
        const objectUrl = URL.createObjectURL(blob);
        this.objectUrls.push(objectUrl);
        prestador.fotoUrl = this.sanitizer.bypassSecurityTrustUrl(objectUrl);
      },
      error: () => {
        prestador.fotoUrl = null;
      }
    });
  });
}

openModal(template: TemplateRef<any>, idPrestador: number) {
  this.idExclusaoPrestador = idPrestador;
  this.modalRef = this.modalService.show(template, {class: 'modal-sm'});
}

}
