import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule, RouterLink,
    MatCardModule, MatFormFieldModule, MatInputModule,
    MatButtonModule, MatIconModule, MatProgressSpinnerModule
  ],
  templateUrl: './login.component.html',
  styleUrl: './login.component.scss'
})
export class LoginComponent {
  private fb = inject(FormBuilder);
  private auth = inject(AuthService);
  private router = inject(Router);

  carregando = false;
  erro = '';

  // Reactive Form com validações
  form = this.fb.group({
    email: ['admin@email.com', [Validators.required, Validators.email]],
    senha: ['senha123', [Validators.required, Validators.minLength(6)]]
  });

  entrar(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.carregando = true;
    this.erro = '';

    this.auth.login(this.form.getRawValue() as any).subscribe({
      next: (resp) => {
        this.carregando = false;
        const destino = resp.perfil === 'CLIENTE' ? '/cliente/cardapio' : '/admin/dashboard';
        this.router.navigate([destino]);
      },
      error: () => {
        this.carregando = false;
        this.erro = 'E-mail ou senha inválidos';
      }
    });
  }
}
