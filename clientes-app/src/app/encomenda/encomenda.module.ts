import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { NgxPaginationModule } from 'ngx-pagination';
import { AlertMessageModule } from '../alert-message/alert-message.module';
import { SharedModule } from '../shared/shared.module';
import { EncomendaAjusteRapidoComponent } from './encomenda-ajuste-rapido/encomenda-ajuste-rapido.component';
import { EncomendaFormComponent } from './encomenda-form/encomenda-form.component';
import { EncomendaListaComponent } from './encomenda-lista/encomenda-lista.component';
import { EntregaMapaComponent } from './entrega-mapa/entrega-mapa.component';
import { EncomendaRoutingModule } from './encomenda-routing.module';

@NgModule({
  declarations: [
    EncomendaListaComponent,
    EncomendaFormComponent,
    EncomendaAjusteRapidoComponent,
    EntregaMapaComponent
  ],
  imports: [
    CommonModule,
    FormsModule,
    RouterModule,
    NgxPaginationModule,
    EncomendaRoutingModule,
    AlertMessageModule,
    SharedModule
  ],
  exports: [
    EncomendaListaComponent,
    EncomendaFormComponent
  ]
})
export class EncomendaModule { }
