import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { AlertMessageModule } from '../alert-message/alert-message.module';
import { SharedModule } from '../shared/shared.module';
import { DestaqueDoDiaFormComponent } from './destaque-do-dia-form/destaque-do-dia-form.component';
import { DestaqueDoDiaListaComponent } from './destaque-do-dia-lista/destaque-do-dia-lista.component';
import { DestaqueDoDiaRoutingModule } from './destaque-do-dia-routing.module';

@NgModule({
  declarations: [
    DestaqueDoDiaListaComponent,
    DestaqueDoDiaFormComponent
  ],
  imports: [
    CommonModule,
    FormsModule,
    RouterModule,
    SharedModule,
    DestaqueDoDiaRoutingModule,
    AlertMessageModule
  ],
  exports: [
    DestaqueDoDiaListaComponent,
    DestaqueDoDiaFormComponent
  ]
})
export class DestaqueDoDiaModule { }
