import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogRef, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatSnackBar } from '@angular/material/snack-bar';
import { CategoriaService } from '../../../core/services/categoria.service';
import { Categoria } from '../../../core/models/models';

@Component({
  selector: 'app-categoria-form',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule, MatDialogModule, MatFormFieldModule,
    MatInputModule, MatButtonModule
  ],
  template: `
    <h2 mat-dialog-title>{{ categoria ? 'Editar' : 'Nova' }} Categoria</h2>
    <mat-dialog-content [formGroup]="form">
      <mat-form-field appearance="outline" class="full-width">
        <mat-label>Nome *</mat-label>
        <input matInput formControlName="nome">
        @if (form.get('nome')?.hasError('required') && form.get('nome')?.touched) { <mat-error>Nome é obrigatório</mat-error> }
        @if (form.get('nome')?.hasError('minlength')) { <mat-error>Mínimo 2 caracteres</mat-error> }
      </mat-form-field>
      <mat-form-field appearance="outline" class="full-width">
        <mat-label>Descrição</mat-label>
        <input matInput formControlName="descricao">
      </mat-form-field>
      <mat-form-field appearance="outline" class="full-width">
        <mat-label>Ordem de exibição</mat-label>
        <input matInput type="number" formControlName="ordem">
      </mat-form-field>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button (click)="ref.close()">Cancelar</button>
      <button mat-raised-button color="primary" (click)="salvar()">💾 Salvar</button>
    </mat-dialog-actions>
  `
})
export class CategoriaFormDialog {
  private fb = inject(FormBuilder);
  private service = inject(CategoriaService);
  private snack = inject(MatSnackBar);
  ref = inject(MatDialogRef<CategoriaFormDialog>);
  categoria = inject<Categoria | null>(MAT_DIALOG_DATA);

  form = this.fb.group({
    nome: [this.categoria?.nome ?? '', [Validators.required, Validators.minLength(2)]],
    descricao: [this.categoria?.descricao ?? ''],
    ordem: [this.categoria?.ordem ?? null]
  });

  salvar(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    const dados = this.form.getRawValue() as any;
    const obs = this.categoria
      ? this.service.atualizar(this.categoria.id, dados)
      : this.service.criar(dados);
    obs.subscribe(() => {
      this.snack.open('Categoria salva!', 'Fechar', { duration: 2500 });
      this.ref.close(true);
    });
  }
}
