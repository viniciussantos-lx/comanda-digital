import { Component, OnInit, OnDestroy, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { PedidoService } from '../../../core/services/pedido.service';
import { Pedido, StatusPedido } from '../../../core/models/models';

@Component({
  selector: 'app-cozinha',
  standalone: true,
  imports: [CommonModule, MatCardModule, MatButtonModule, MatIconModule],
  templateUrl: './cozinha.component.html',
  styleUrl: './cozinha.component.scss'
})
export class CozinhaComponent implements OnInit, OnDestroy {
  private pedidoService = inject(PedidoService);
  private timer?: any;

  pedidos = signal<Pedido[]>([]);

  colunas: { status: StatusPedido; titulo: string }[] = [
    { status: 'RECEBIDO', titulo: 'Recebidos' },
    { status: 'CONFIRMADO', titulo: 'Confirmados' },
    { status: 'EM_PREPARO', titulo: 'Em Preparo' }
  ];

  ngOnInit(): void {
    this.carregar();
    this.timer = setInterval(() => this.carregar(), 30000); // atualiza a cada 30s
  }
  ngOnDestroy(): void { if (this.timer) clearInterval(this.timer); }

  carregar(): void {
    this.pedidoService.listarTodos().subscribe(page => this.pedidos.set(page.content ?? []));
  }

  porStatus(status: StatusPedido): Pedido[] {
    return this.pedidos().filter(p => p.status === status);
  }

  minutos(criadoEm: string): number {
    return Math.floor((Date.now() - new Date(criadoEm).getTime()) / 60000);
  }

  avancar(p: Pedido, status: StatusPedido): void {
    this.pedidoService.avancarStatus(p.id, status).subscribe(() => this.carregar());
  }
}
