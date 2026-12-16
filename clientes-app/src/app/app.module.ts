import { ProdutoModule } from './produto/produto.module';
import { CardapioModule } from './cardapio/cardapio.module';
import { PratoDoDiaModule } from './prato-do-dia/prato-do-dia.module';
import { DestaqueDoDiaModule } from './destaque-do-dia/destaque-do-dia.module';
import { EncomendaModule } from './encomenda/encomenda.module';
import { BrindeModule } from './brinde/brinde.module';
import { RelatoriosModule } from './relatorios/relatorios.module';
import { NatalinosModule } from './natalinos/natalinos.module';
import { SharedModule } from './shared/shared.module';
import { PacoteModule } from './pacote/pacote.module';

import { PrestadorModule } from './prestador/prestador.module';
import { UsuariosModule } from './usuarios/usuarios.module';
import { SistemaInfoModule } from './sistema-info/sistema-info.module';
import { RecaptchaModule } from "ng-recaptcha";
import { BrowserModule } from '@angular/platform-browser';
import { NgModule, CUSTOM_ELEMENTS_SCHEMA, ErrorHandler  } from '@angular/core';
import { HttpClientModule, HTTP_INTERCEPTORS } from '@angular/common/http'
import { FormsModule } from '@angular/forms'

import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';

import { TemplateModule } from './template/template.module';
import { HomeComponent } from './home/home.component'
import { GraficosComponent } from './graficos/graficos.component';
import { ClientesModule } from './clientes/clientes.module';
import { ClientesService } from './clientes.service'
import { ServicoPrestadoModule } from './servico-prestado/servico-prestado.module'
import { ServicoPrestadoService } from './servico-prestado.service';
import { LoginComponent } from './login/login.component';
import { CadastroSolicitacaoComponent } from './login/cadastro-solicitacao.component';
import { ConfirmarCadastroComponent } from './login/confirmar-cadastro.component';
import { LayoutComponent } from './layout/layout.component'
import { AuthService } from './auth.service';
import { TokenInterceptor } from './token.interceptor';
import { LoadingInterceptor } from './loading.interceptor';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { ToastrModule } from 'ngx-toastr';
import { NgxPaginationModule } from 'ngx-pagination';
import {LocationStrategy, HashLocationStrategy, DatePipe} from '@angular/common';
import { ChartsModule } from 'ng2-charts';
import { GlobalErrorHandler } from './global-error-handler';

import { AlertModule } from 'ngx-bootstrap/alert';
import { AlertMessageFormComponent } from './alert-message-form/alert-message-form.component';
import { AlertMessageModule } from './alert-message/alert-message.module';

@NgModule({
  declarations: [
    AppComponent,
    HomeComponent,
    GraficosComponent,
    LoginComponent,
    CadastroSolicitacaoComponent,
    ConfirmarCadastroComponent,
    LayoutComponent,
  ],
  imports: [
    BrowserModule,
    RecaptchaModule,
    FormsModule,
    HttpClientModule,
    AppRoutingModule,
    NgxPaginationModule,
    TemplateModule,
    ClientesModule,
    ServicoPrestadoModule,
    PrestadorModule,
    UsuariosModule,
    ProdutoModule,
    CardapioModule,
    PratoDoDiaModule,
    DestaqueDoDiaModule,
    EncomendaModule,
    BrindeModule,
    RelatoriosModule,
    NatalinosModule,
    BrowserAnimationsModule, // required animations module
    ToastrModule.forRoot(), // ToastrModule added
    SistemaInfoModule,
    ChartsModule,
    PacoteModule,
    SharedModule,
    AlertMessageModule
  ],

  providers: [
    ClientesService,
    ServicoPrestadoService,
    AuthService,
    {
      provide: HTTP_INTERCEPTORS,
      useClass: TokenInterceptor,
      multi: true
    },
    {
      provide: HTTP_INTERCEPTORS,
      useClass: LoadingInterceptor,
      multi: true
    },
    { provide: ErrorHandler, useClass: GlobalErrorHandler },
    {provide: LocationStrategy, useClass: HashLocationStrategy},
    DatePipe
  ],
  bootstrap: [AppComponent]
})
export class AppModule { }
