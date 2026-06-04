import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogRef, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar } from '@angular/material/snack-bar';
import { CarrinhoService } from '../../../core/services/carrinho.service';
import { Prato } from '../../../core/models/models';

@Component({
  selector: 'app-adicionar-item',
  standalone: true,
  imports: [CommonModule, FormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatButtonModule, MatIconModule],
  template: `
    <h2 mat-dialog-title>{{ prato.nome }}</h2>
    <mat-dialog-content>
      <p class="preco">{{ prato.precoVenda | currency:'BRL' }}</p>
      <mat-form-field appearance="outline" class="full-width">
        <mat-label>Observações (opcional)</mat-label>
        <input matInput [(ngModel)]="observacoes" placeholder="Ex: sem cebola">
      </mat-form-field>
      <div class="qtd-row">
        <span>Quantidade:</span>
        <button mat-icon-button (click)="alterar(-1)"><mat-icon>remove</mat-icon></button>
        <strong>{{ quantidade }}</strong>
        <button mat-icon-button (click)="alterar(1)"><mat-icon>add</mat-icon></button>
        <span class="spacer"></span>
        <strong class="subtotal">{{ prato.precoVenda * quantidade | currency:'BRL' }}</strong>
      </div>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button (click)="ref.close()">Cancelar</button>
      <button mat-raised-button color="primary" (click)="adicionar()">Adicionar ao carrinho</button>
    </mat-dialog-actions>
  `,
  styles: [`
    .preco { font-size: 20px; font-weight: 700; color: #ff5722; margin: 0 0 16px; }
    .qtd-row { display: flex; align-items: center; gap: 8px; margin-top: 8px; }
    .subtotal { font-size: 18px; color: #ff5722; }
    .spacer { flex: 1; }
  `]
})
export class AdicionarItemDialog {
  ref = inject(MatDialogRef<AdicionarItemDialog>);
  prato = inject<Prato>(MAT_DIALOG_DATA);
  private carrinho = inject(CarrinhoService);
  private snack = inject(MatSnackBar);

  quantidade = 1;
  observacoes = '';

  alterar(d: number): void { this.quantidade = Math.max(1, Math.min(50, this.quantidade + d)); }

  adicionar(): void {
    this.carrinho.adicionar(this.prato, this.quantidade, this.observacoes);
    this.snack.open(`${this.quantidade}× ${this.prato.nome} adicionado!`, 'Fechar', { duration: 2000 });
    this.ref.close();
  }
}
