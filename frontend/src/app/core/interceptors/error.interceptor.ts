import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

/**
 * Interceptor global de tratamento de erros HTTP.
 * Exibe toast (snackbar) e trata 401/403.
 */
export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const snack = inject(MatSnackBar);
  const router = inject(Router);
  const auth = inject(AuthService);

  return next(req).pipe(
    catchError((err: HttpErrorResponse) => {
      let msg = 'Ocorreu um erro inesperado';

      if (err.status === 0) {
        msg = 'Servidor indisponível. Verifique se a API está rodando.';
      } else if (err.status === 401) {
        msg = 'Sessão expirada. Faça login novamente.';
        auth.logout();
        router.navigate(['/login']);
      } else if (err.status === 403) {
        msg = 'Você não tem permissão para esta ação.';
      } else if (err.error?.erro) {
        msg = err.error.erro;
      } else if (err.error?.message) {
        msg = err.error.message;
      }

      snack.open(msg, 'Fechar', { duration: 4000, panelClass: 'snack-error' });
      return throwError(() => err);
    })
  );
};
