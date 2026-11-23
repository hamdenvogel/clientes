import { Injectable } from '@angular/core';
import { CanActivate, Router } from '@angular/router';

/**
 * Impede acesso às rotas de CRUD de usuários (lista/form).
 * Cadastro público e login permanecem em /login, /cadastro, etc.
 */
@Injectable({
  providedIn: 'root'
})
export class UsuariosBloqueadoGuard implements CanActivate {

  constructor(private router: Router) {}

  canActivate(): boolean {
    this.router.navigate(['/home']);
    return false;
  }
}
