import { NgModule } from '@angular/core';
import { Routes, RouterModule } from '@angular/router';
import { AuthGuard } from '../auth.guard';
import { LayoutComponent } from '../layout/layout.component';
import { RelatoriosComponent } from './relatorios.component';

const routes: Routes = [
  {
    path: 'relatorios',
    canActivate: [AuthGuard],
    component: LayoutComponent,
    children: [
      { path: '', component: RelatoriosComponent },
      { path: '**', component: RelatoriosComponent }
    ]
  }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class RelatoriosRoutingModule { }
