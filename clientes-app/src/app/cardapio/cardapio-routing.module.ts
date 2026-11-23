import { NgModule } from '@angular/core';
import { Routes, RouterModule } from '@angular/router';
import { AuthGuard } from '../auth.guard';
import { LayoutComponent } from '../layout/layout.component';
import { CardapioComponent } from './cardapio.component';

const routes: Routes = [
  {
    path: 'cardapio',
    canActivate: [AuthGuard],
    component: LayoutComponent,
    children: [
      { path: '', component: CardapioComponent },
      { path: '**', component: CardapioComponent }
    ]
  }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class CardapioRoutingModule { }
