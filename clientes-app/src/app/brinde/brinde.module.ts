import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { ModalModule } from 'ngx-bootstrap/modal';
import { AlertMessageModule } from '../alert-message/alert-message.module';
import { BrindeFormComponent } from './brinde-form/brinde-form.component';
import { BrindeListaComponent } from './brinde-lista/brinde-lista.component';
import { BrindeRoutingModule } from './brinde-routing.module';

@NgModule({
  declarations: [
    BrindeListaComponent,
    BrindeFormComponent
  ],
  imports: [
    CommonModule,
    FormsModule,
    RouterModule,
    BrindeRoutingModule,
    ModalModule.forRoot(),
    AlertMessageModule
  ],
  exports: [
    BrindeListaComponent,
    BrindeFormComponent
  ]
})
export class BrindeModule { }
