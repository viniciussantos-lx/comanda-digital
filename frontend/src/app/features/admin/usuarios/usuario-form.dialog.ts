import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogRef, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatSnackBar } from '@angular/material/snack-bar';
import { UsuarioService } from '../../../core/services/usuario.service';
import { Usuario, Perfil } from '../../../core/models/models';

@Component({
  selector: 'app-usuario-form',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule, MatDialogModule, MatFormFieldModule,
    MatInputModule, MatSelectModule, MatButtonModule
  ],
  templateUrl: './usuario-form.dialog.html',
  styleUrl: './usuario-form.dialog.scss'
})
export class UsuarioFormDialog {
  private fb = inject(FormBuilder);
  private service = inject(UsuarioService);
  private snack = inject(MatSnackBar);
  ref = inject(MatDialogRef<UsuarioFormDialog>);
  usuario = inject<Usuario | null>(MAT_DIALOG_DATA);

  perfis: Perfil[] = ['ADMIN', 'GERENTE', 'COZINHEIRO', 'CLIENTE'];

  form = this.fb.group({
    nome: [this.usuario?.nome ?? '', [Validators.required, Validators.minLength(2)]],
    email: [this.usuario?.email ?? '', [Validators.required, Validators.email]],
    // Senha obrigatória só na criação; na edição pode ficar em branco (não altera)
    senha: ['', this.usuario ? [] : [Validators.required, Validators.minLength(6)]],
    telefone: [this.usuario?.telefone ?? ''],
    endereco: [this.usuario?.endereco ?? ''],
    perfil: [this.usuario?.perfil ?? 'COZINHEIRO' as Perfil, Validators.required]
  });

  salvar(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    const dados = this.form.getRawValue() as any;
    const obs = this.usuario
      ? this.service.atualizar(this.usuario.id, dados)
      : this.service.criar(dados);
    obs.subscribe(() => {
      this.snack.open('Usuário salvo!', 'Fechar', { duration: 2500 });
      this.ref.close(true);
    });
  }
}
