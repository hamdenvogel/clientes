import { NgModule } from '@angular/core';
import { Routes, RouterModule } from '@angular/router';
import { AuthGuard } from '../auth.guard';
import { LayoutComponent } from '../layout/layout.component';
import { NatalinosComponent } from './natalinos.component';

const routes: Routes = [
  {
    path: 'natalinos',
    canActivate: [AuthGuard],
    component: LayoutComponent,
    children: [
      { path: '', component: NatalinosComponent },
      { path: '**', component: NatalinosComponent }
    ]
  }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class NatalinosRoutingModule { }
