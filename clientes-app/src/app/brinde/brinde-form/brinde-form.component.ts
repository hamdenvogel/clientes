import { Component, OnDestroy, OnInit } from '@angular/core';
import { DomSanitizer } from '@angular/platform-browser';
import { ActivatedRoute, Params, Router } from '@angular/router';
import { Observable } from 'rxjs';
import { Alert } from 'src/app/alert';
import { Constants } from 'src/app/shared/constants';
import { BrindeService } from '../../brinde.service';
import { Brinde } from '../brinde';

@Component({
  selector: 'app-brinde-form',
  templateUrl: './brinde-form.component.html',
  styleUrls: ['./brinde-form.component.css']
})
export class BrindeFormComponent implements OnInit, OnDestroy {

  brinde: Brinde = new Brinde();
  id: number;
  listAlerts: Alert[] = [];
  arquivoSelecionado: File = null;
  previewLocal: any = null;
  readonly TimeOut = Constants.TIMEOUT;
  private objectUrls: string[] = [];

  constructor(
    private service: BrindeService,
    private sanitizer: DomSanitizer,
    private router: Router,
    private activatedRoute: ActivatedRoute
  ) {
    this.brinde.estoque = 0;
    this.brinde.ativo = true;
  }

  ngOnInit(): void {
    const params: Observable<Params> = this.activatedRoute.params;
    params.subscribe(urlParams => {
      this.id = urlParams['id'] ? +urlParams['id'] : null;
      if (this.id) {
        this.service.obterPorId(this.id).subscribe({
          next: (res) => {
            this.brinde = res;
            if (res.temFoto) {
              this.carregarFotoAtual(res.id);
            }
          },
          error: () => this.pushAlert('danger', 'Brinde não encontrado.')
        });
      }
    });
  }

  ngOnDestroy(): void {
    this.objectUrls.forEach(url => URL.revokeObjectURL(url));
  }

  onFileChange(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input?.files?.[0];
    if (!file) {
      return;
    }
    if (!file.type.startsWith('image/')) {
      this.pushAlert('danger', 'Selecione uma imagem (JPEG, PNG ou WEBP).');
      return;
    }
    this.arquivoSelecionado = file;
    const objectUrl = URL.createObjectURL(file);
    this.objectUrls.push(objectUrl);
    this.previewLocal = this.sanitizer.bypassSecurityTrustUrl(objectUrl);
  }

  onSubmit(): void {
    if (!this.brinde.nome || !this.brinde.nome.trim()) {
      this.pushAlert('danger', 'Nome é obrigatório.');
      return;
    }
    if (this.brinde.estoque == null || this.brinde.estoque < 0) {
      this.pushAlert('danger', 'Estoque não pode ser negativo.');
      return;
    }

    if (this.id) {
      this.brinde.id = this.id;
      this.service.atualizar(this.brinde).subscribe({
        next: (res) => this.aposSalvar(res, 'Brinde atualizado com sucesso.'),
        error: (err) => this.pushAlert('danger', this.msgErro(err))
      });
    } else {
      this.service.salvar(this.brinde).subscribe({
        next: (res) => this.aposSalvar(res, 'Brinde criado com sucesso.'),
        error: (err) => this.pushAlert('danger', this.msgErro(err))
      });
    }
  }

  removerFoto(): void {
    if (!this.id) {
      this.arquivoSelecionado = null;
      this.previewLocal = null;
      this.brinde.fotoUrl = null;
      return;
    }
    this.service.removerFoto(this.id).subscribe({
      next: () => {
        this.brinde.temFoto = false;
        this.brinde.fotoUrl = null;
        this.previewLocal = null;
        this.arquivoSelecionado = null;
        this.pushAlert('success', 'Foto removida.');
      },
      error: (err) => this.pushAlert('danger', this.msgErro(err))
    });
  }

  voltar(): void {
    this.router.navigate(['/brinde/lista']);
  }

  get fotoExibida(): any {
    return this.previewLocal || this.brinde.fotoUrl || null;
  }

  private aposSalvar(res: Brinde, msg: string): void {
    this.brinde = res;
    this.id = res.id;
    if (this.arquivoSelecionado) {
      this.service.uploadFoto(res.id, this.arquivoSelecionado).subscribe({
        next: () => {
          this.pushAlert('success', msg);
          this.router.navigate(['/brinde/lista']);
        },
        error: (err) => this.pushAlert('danger', this.msgErro(err) || 'Brinde salvo, mas a foto falhou.')
      });
      return;
    }
    this.pushAlert('success', res?.infoResponseDTO?.mensagem || msg);
    this.router.navigate(['/brinde/lista']);
  }

  private carregarFotoAtual(id: number): void {
    this.service.obterFoto(id).subscribe({
      next: (blob) => {
        if (!blob || blob.size === 0) {
          return;
        }
        const objectUrl = URL.createObjectURL(blob);
        this.objectUrls.push(objectUrl);
        this.brinde.fotoUrl = this.sanitizer.bypassSecurityTrustUrl(objectUrl);
      },
      error: () => this.brinde.fotoUrl = null
    });
  }

  private msgErro(err: any): string {
    return err?.error?.message || err?.error?.mensagem || err?.message || 'Não foi possível salvar.';
  }

  private pushAlert(type: string, msg: string): void {
    this.listAlerts = [{ type, msg, timeout: this.TimeOut }];
  }
}
