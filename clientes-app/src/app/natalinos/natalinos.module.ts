import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { SharedModule } from '../shared/shared.module';
import { NatalinosComponent } from './natalinos.component';
import { NatalinosRoutingModule } from './natalinos-routing.module';

@NgModule({
  declarations: [NatalinosComponent],
  imports: [
    CommonModule,
    FormsModule,
    RouterModule,
    SharedModule,
    NatalinosRoutingModule
  ],
  exports: [NatalinosComponent]
})
export class NatalinosModule { }
