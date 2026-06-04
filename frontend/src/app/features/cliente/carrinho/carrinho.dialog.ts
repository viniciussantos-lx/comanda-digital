import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { MatDialogRef, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatRadioModule } from '@angular/material/radio';
import { MatSnackBar } from '@angular/material/snack-bar';
import { CarrinhoService } from '../../../core/services/carrinho.service';
import { PedidoService } from '../../../core/services/pedido.service';

@Component({
  selector: 'app-carrinho-dialog',
  standalone: true,
  imports: [
    CommonModule, FormsModule, MatDialogModule, MatFormFieldModule,
    MatInputModule, MatButtonModule, MatIconModule, MatRadioModule
  ],
  templateUrl: './carrinho.dialog.html',
  styleUrl: './carrinho.dialog.scss'
})
export class CarrinhoDialog {
  ref = inject(MatDialogRef<CarrinhoDialog>);
  carrinho = inject(CarrinhoService);
  private pedidoService = inject(PedidoService);
  private snack = inject(MatSnackBar);
  private router = inject(Router);

  endereco = '';
  observacoes = '';
  formaPagamento = 'Dinheiro';
  troco = '';
  enviando = signal(false);

  formasPagamento = ['Dinheiro', 'Cartão Débito', 'Cartão Crédito', 'PIX'];

  emoji(nome: string): string {
    const m: Record<string, string> = { frango:'🍗', salmão:'🐟', espaguete:'🍝', omelete:'🍳', parmeg:'🥩' };
    for (const k in m) if (nome.toLowerCase().includes(k)) return m[k];
    return '🍽️';
  }

  confirmar(): void {
    if (this.carrinho.itens().length === 0) { this.snack.open('Carrinho vazio', 'Fechar', { duration: 2000 }); return; }
    if (!this.endereco.trim()) { this.snack.open('Informe o endereço de entrega', 'Fechar', { duration: 2000 }); return; }

    this.enviando.set(true);
    const pagamento = this.formaPagamento === 'Dinheiro' && this.troco
      ? `Dinheiro (troco para R$ ${this.troco})` : this.formaPagamento;
    const obs = [this.observacoes, `Pagamento: ${pagamento}`].filter(Boolean).join(' | ');

    this.pedidoService.criar({
      enderecoEntrega: this.endereco,
      observacoes: obs,
      itens: this.carrinho.itens().map(i => ({
        pratoId: i.prato.id, quantidade: i.quantidade, observacoes: i.observacoes || undefined
      }))
    }).subscribe({
      next: (pedido) => {
        this.snack.open(`✅ Pedido #${pedido.id} confirmado!`, 'Fechar', { duration: 3000 });
        this.carrinho.limpar();
        this.ref.close();
        this.router.navigate(['/cliente/meus-pedidos']);
      },
      error: () => this.enviando.set(false)
    });
  }
}
