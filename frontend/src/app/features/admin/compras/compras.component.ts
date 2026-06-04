import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { CompraService } from '../../../core/services/compra.service';
import { PedidoCompra } from '../../../core/models/models';

@Component({
  selector: 'app-compras',
  standalone: true,
  imports: [CommonModule, MatCardModule, MatTableModule, MatButtonModule, MatIconModule, MatProgressSpinnerModule],
  templateUrl: './compras.component.html'
})
export class ComprasComponent implements OnInit {
  private service = inject(CompraService);
  private snack = inject(MatSnackBar);

  compras = signal<PedidoCompra[]>([]);
  carregando = signal(true);
  colunas = ['id', 'fornecedor', 'total', 'status', 'data', 'acoes'];

  ngOnInit(): void { this.carregar(); }

  carregar(): void {
    this.carregando.set(true);
    this.service.listar().subscribe({
      next: (page) => { this.compras.set(page.content ?? []); this.carregando.set(false); },
      error: () => this.carregando.set(false)
    });
  }

  enviar(c: PedidoCompra): void {
    this.service.enviar(c.id).subscribe(() => { this.snack.open('Pedido enviado!', 'Fechar', { duration: 2000 }); this.carregar(); });
  }
  receber(c: PedidoCompra): void {
    this.service.receber(c.id).subscribe(() => { this.snack.open('Mercadoria recebida! Estoque atualizado.', 'Fechar', { duration: 2500 }); this.carregar(); });
  }
}
