import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { ModalModule } from 'ngx-bootstrap/modal';
import { AlertMessageModule } from '../alert-message/alert-message.module';
import { SharedModule } from '../shared/shared.module';
import { PratoDoDiaFormComponent } from './prato-do-dia-form/prato-do-dia-form.component';
import { PratoDoDiaListaComponent } from './prato-do-dia-lista/prato-do-dia-lista.component';
import { PratoDoDiaRoutingModule } from './prato-do-dia-routing.module';

@NgModule({
  declarations: [
    PratoDoDiaListaComponent,
    PratoDoDiaFormComponent
  ],
  imports: [
    CommonModule,
    FormsModule,
    RouterModule,
    SharedModule,
    PratoDoDiaRoutingModule,
    ModalModule.forRoot(),
    AlertMessageModule
  ],
  exports: [
    PratoDoDiaListaComponent,
    PratoDoDiaFormComponent
  ]
})
export class PratoDoDiaModule { }
