import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { Perfil } from '../models/models';

/**
 * Guard que bloqueia acesso conforme o perfil do usuário.
 * Uso: canActivate: [roleGuard(['ADMIN','GERENTE'])]
 */
export const roleGuard = (perfisPermitidos: Perfil[]): CanActivateFn => {
  return () => {
    const auth = inject(AuthService);
    const router = inject(Router);

    if (auth.temPerfil(perfisPermitidos)) return true;

    // Redireciona para a área correta conforme o perfil
    if (auth.perfil() === 'CLIENTE') {
      router.navigate(['/cliente/cardapio']);
    } else if (auth.isLogado()) {
      router.navigate(['/admin/dashboard']);
    } else {
      router.navigate(['/login']);
    }
    return false;
  };
};
