import { NgModule } from '@angular/core';
import { Routes, RouterModule } from '@angular/router';
import { AuthGuard } from '../auth.guard';
import { LayoutComponent } from '../layout/layout.component';
import { DestaqueDoDiaFormComponent } from './destaque-do-dia-form/destaque-do-dia-form.component';
import { DestaqueDoDiaListaComponent } from './destaque-do-dia-lista/destaque-do-dia-lista.component';

const routes: Routes = [
  {
    path: 'destaque-do-dia',
    canActivate: [AuthGuard],
    component: LayoutComponent,
    children: [
      { path: 'form', component: DestaqueDoDiaFormComponent },
      { path: 'form/:id', component: DestaqueDoDiaFormComponent },
      { path: 'lista', component: DestaqueDoDiaListaComponent },
      { path: '', redirectTo: '/destaque-do-dia/lista', pathMatch: 'full' },
      { path: '**', component: DestaqueDoDiaListaComponent }
    ]
  }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class DestaqueDoDiaRoutingModule { }
