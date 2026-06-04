import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogRef, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatSnackBar } from '@angular/material/snack-bar';
import { IngredienteService } from '../../../core/services/ingrediente.service';
import { Ingrediente } from '../../../core/models/models';

@Component({
  selector: 'app-ingrediente-form',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule, MatDialogModule, MatFormFieldModule,
    MatInputModule, MatSelectModule, MatButtonModule
  ],
  templateUrl: './ingrediente-form.dialog.html',
  styleUrl: './ingrediente-form.dialog.scss'
})
export class IngredienteFormDialog {
  private fb = inject(FormBuilder);
  private service = inject(IngredienteService);
  private snack = inject(MatSnackBar);
  ref = inject(MatDialogRef<IngredienteFormDialog>);
  ingrediente = inject<Ingrediente | null>(MAT_DIALOG_DATA);

  unidades = ['KG', 'G', 'L', 'ML', 'UN'];

  form = this.fb.group({
    nome: [this.ingrediente?.nome ?? '', [Validators.required, Validators.minLength(2)]],
    sku: [this.ingrediente?.sku ?? ''],
    unidadeMedida: [this.ingrediente?.unidadeMedida ?? 'KG', Validators.required],
    custoUnitario: [this.ingrediente?.custoUnitario ?? 0, [Validators.required, Validators.min(0.0001)]],
    estoqueMinimo: [this.ingrediente?.estoqueMinimo ?? 0, [Validators.required, Validators.min(0)]]
  });

  salvar(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    const dados = this.form.getRawValue() as any;
    const obs = this.ingrediente
      ? this.service.atualizar(this.ingrediente.id, dados)
      : this.service.criar(dados);
    obs.subscribe(() => {
      this.snack.open('Ingrediente salvo!', 'Fechar', { duration: 2500 });
      this.ref.close(true);
    });
  }
}
