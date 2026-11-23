import { NgModule } from '@angular/core';
import { Routes, RouterModule } from '@angular/router';
import { AuthGuard } from '../auth.guard';
import { LayoutComponent } from '../layout/layout.component';
import { BrindeFormComponent } from './brinde-form/brinde-form.component';
import { BrindeListaComponent } from './brinde-lista/brinde-lista.component';

const routes: Routes = [
  {
    path: 'brinde',
    canActivate: [AuthGuard],
    component: LayoutComponent,
    children: [
      { path: 'form', component: BrindeFormComponent },
      { path: 'form/:id', component: BrindeFormComponent },
      { path: 'lista', component: BrindeListaComponent },
      { path: '', redirectTo: '/brinde/lista', pathMatch: 'full' },
      { path: '**', component: BrindeListaComponent }
    ]
  }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class BrindeRoutingModule { }
