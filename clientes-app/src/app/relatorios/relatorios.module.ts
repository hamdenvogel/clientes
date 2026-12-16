import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ChartsModule } from 'ng2-charts';
import { NgxPaginationModule } from 'ngx-pagination';
import { RelatoriosComponent } from './relatorios.component';
import { RelatoriosRoutingModule } from './relatorios-routing.module';

@NgModule({
  declarations: [
    RelatoriosComponent
  ],
  imports: [
    CommonModule,
    FormsModule,
    ChartsModule,
    NgxPaginationModule,
    RelatoriosRoutingModule
  ],
  exports: [
    RelatoriosComponent
  ]
})
export class RelatoriosModule { }
