import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatDialogRef, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';

@Component({
  selector: 'app-cancelar-dialog',
  standalone: true,
  imports: [FormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title>Cancelar pedido</h2>
    <mat-dialog-content>
      <mat-form-field appearance="outline" class="full-width">
        <mat-label>Motivo do cancelamento *</mat-label>
        <input matInput [(ngModel)]="motivo" placeholder="Ex: cliente desistiu">
      </mat-form-field>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button (click)="ref.close()">Voltar</button>
      <button mat-raised-button color="warn" [disabled]="!motivo.trim()" (click)="ref.close(motivo)">Cancelar pedido</button>
    </mat-dialog-actions>
  `
})
export class CancelarDialog {
  ref = inject(MatDialogRef<CancelarDialog>);
  motivo = '';
}
