import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';

import { ProdutoRoutingModule } from './produto-routing.module';
import { ProdutoListaComponent } from './produto-lista/produto-lista.component';
import { ProdutoFormComponent } from './produto-form/produto-form.component';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { BsDatepickerModule } from 'ngx-bootstrap/datepicker';
import { NgxPaginationModule } from 'ngx-pagination';
import { ModalModule } from 'ngx-bootstrap/modal';
import { AlertMessageModule } from '../alert-message/alert-message.module';
import { SharedModule } from '../shared/shared.module';

@NgModule({
  declarations: [
    ProdutoListaComponent,
    ProdutoFormComponent
  ],
  imports: [
    CommonModule,
    ProdutoRoutingModule,
    FormsModule,
    RouterModule,
    BrowserAnimationsModule,
    BsDatepickerModule.forRoot(),
    NgxPaginationModule,
    ModalModule.forRoot(),
    AlertMessageModule,
    SharedModule
  ], exports: [
    ProdutoListaComponent,
    ProdutoFormComponent
  ]
})
export class ProdutoModule { }
