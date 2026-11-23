import { NgModule } from '@angular/core';
import { Routes, RouterModule } from '@angular/router';
import { AuthGuard } from '../auth.guard';
import { LayoutComponent } from '../layout/layout.component';
import { EncomendaFormComponent } from './encomenda-form/encomenda-form.component';
import { EncomendaListaComponent } from './encomenda-lista/encomenda-lista.component';

const routes: Routes = [
  {
    path: 'encomenda',
    canActivate: [AuthGuard],
    component: LayoutComponent,
    children: [
      { path: 'form', component: EncomendaFormComponent },
      { path: 'form/:id', component: EncomendaFormComponent },
      { path: 'lista', component: EncomendaListaComponent },
      { path: '', redirectTo: '/encomenda/lista', pathMatch: 'full' },
      { path: '**', component: EncomendaListaComponent }
    ]
  }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class EncomendaRoutingModule { }
