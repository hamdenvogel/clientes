import { PacoteService } from './../pacote.service';
import { TotalPacotes } from './../pacote/totalPacotes';
import { PrestadorService } from './../prestador.service';
import { InfoService } from './../info.service';
import { TotalUsuarios } from './../clientes/totalUsuarios';
import { UsuariosService } from './../usuarios.service';
import { TotalServicos } from './../clientes/totalServicos';
import { Component, OnInit } from '@angular/core';
import { ClientesService } from '../clientes.service';
import { TotalClientes } from '../clientes/totalClientes';
import { ServicoPrestadoService } from '../servico-prestado.service';
import { TotalPrestadores } from '../prestador/totalPrestadores';

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.css']
})
export class HomeComponent implements OnInit {
  totalClientes: TotalClientes;
  totalClientesCadastrados: number;
  totalServicos: TotalServicos;
  totalServicosCadastrados: number;
  totalUsuarios: TotalUsuarios;
  totalUsuariosCadastrados: number;
  totalPrestadores: TotalPrestadores;
  totalPrestadoresCadastrados: number;
  totalPacotes: TotalPacotes;
  totalPacotesCadastrados: number;
  nameApp: string;
  versionApp: string;
  authorApp: string;

  constructor(
    private clienteService: ClientesService,
    private servicosPrestadosService: ServicoPrestadoService,
    private usuarioService: UsuariosService,
    private infoService: InfoService,
    private prestadorService: PrestadorService,
    private pacoteService: PacoteService
  ) {
    this.totalClientes = new TotalClientes();
    this.totalServicos = new TotalServicos();
    this.totalUsuarios = new TotalUsuarios();
    this.totalPrestadores = new TotalPrestadores();
    this.totalPacotes = new TotalPacotes();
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

    this.pacoteService
      .totalPacotes()
      .subscribe(resposta => {
        this.totalPacotes = resposta;
        this.totalPacotesCadastrados = this.totalPacotes.totalPacotes;
      });

    this.infoService
      .getInfo()
      .subscribe(resposta => {
        this.nameApp = resposta.nameApp;
        this.versionApp = resposta.versionApp;
        this.authorApp = resposta.authorApp;
      });
  }

}
