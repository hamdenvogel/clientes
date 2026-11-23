import { NgModule } from '@angular/core';
import { Routes, RouterModule } from '@angular/router';
import { AuthGuard } from '../auth.guard';
import { LayoutComponent } from '../layout/layout.component';
import { PratoDoDiaFormComponent } from './prato-do-dia-form/prato-do-dia-form.component';
import { PratoDoDiaListaComponent } from './prato-do-dia-lista/prato-do-dia-lista.component';

const routes: Routes = [
  {
    path: 'prato-do-dia',
    canActivate: [AuthGuard],
    component: LayoutComponent,
    children: [
      { path: 'form', component: PratoDoDiaFormComponent },
      { path: 'form/:id', component: PratoDoDiaFormComponent },
      { path: 'lista', component: PratoDoDiaListaComponent },
      { path: '', redirectTo: '/prato-do-dia/lista', pathMatch: 'full' },
      { path: '**', component: PratoDoDiaListaComponent }
    ]
  }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class PratoDoDiaRoutingModule { }
