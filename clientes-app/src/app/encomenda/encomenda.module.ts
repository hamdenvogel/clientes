import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { NgxPaginationModule } from 'ngx-pagination';
import { AlertMessageModule } from '../alert-message/alert-message.module';
import { EncomendaFormComponent } from './encomenda-form/encomenda-form.component';
import { EncomendaListaComponent } from './encomenda-lista/encomenda-lista.component';
import { EntregaMapaComponent } from './entrega-mapa/entrega-mapa.component';
import { EncomendaRoutingModule } from './encomenda-routing.module';

@NgModule({
  declarations: [
    EncomendaListaComponent,
    EncomendaFormComponent,
    EntregaMapaComponent
  ],
  imports: [
    CommonModule,
    FormsModule,
    RouterModule,
    NgxPaginationModule,
    EncomendaRoutingModule,
    AlertMessageModule
  ],
  exports: [
    EncomendaListaComponent,
    EncomendaFormComponent
  ]
})
export class EncomendaModule { }
