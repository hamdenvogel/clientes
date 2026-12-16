import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { PhonePipe } from './phone-pipe/phone.pipe';
import { OnlyNumbersDirective } from './only-numbers/only-numbers.directive';
import { EnderecoInvalidoModalComponent } from './endereco-invalido-modal/endereco-invalido-modal.component';
import { FotoInvalidaModalComponent } from './foto-invalida-modal/foto-invalida-modal.component';
import { FotoZoomModalComponent } from './foto-zoom-modal/foto-zoom-modal.component';
import { UiLoadingComponent } from './ui-loading/ui-loading.component';

@NgModule({
  declarations: [
    PhonePipe,
    OnlyNumbersDirective,
    EnderecoInvalidoModalComponent,
    FotoInvalidaModalComponent,
    FotoZoomModalComponent,
    UiLoadingComponent
  ],
  imports: [
    CommonModule
  ],
  exports: [
    PhonePipe,
    OnlyNumbersDirective,
    EnderecoInvalidoModalComponent,
    FotoInvalidaModalComponent,
    FotoZoomModalComponent,
    UiLoadingComponent
  ]
})
export class SharedModule { }
