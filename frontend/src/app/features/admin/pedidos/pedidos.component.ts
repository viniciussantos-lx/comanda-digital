import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatChipsModule } from '@angular/material/chips';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { PedidoService } from '../../../core/services/pedido.service';
import { Pedido, StatusPedido } from '../../../core/models/models';
import { CancelarDialog } from './cancelar.dialog';

@Component({
  selector: 'app-pedidos',
  standalone: true,
  imports: [
    CommonModule, MatCardModule, MatTableModule, MatButtonModule,
    MatIconModule, MatChipsModule, MatDialogModule, MatProgressSpinnerModule
  ],
  templateUrl: './pedidos.component.html',
  styleUrl: './pedidos.component.scss'
})
export class PedidosComponent implements OnInit {
  private pedidoService = inject(PedidoService);
  private dialog = inject(MatDialog);

  pedidos = signal<Pedido[]>([]);
  carregando = signal(true);
  filtro = signal<string>('todos');

  colunas = ['id', 'cliente', 'itens', 'total', 'status', 'criado', 'acoes'];
  filtros = ['todos', 'RECEBIDO', 'CONFIRMADO', 'EM_PREPARO', 'PRONTO', 'FINALIZADO', 'CANCELADO'];

  pedidosFiltrados = computed(() => {
    const f = this.filtro();
    return f === 'todos' ? this.pedidos() : this.pedidos().filter(p => p.status === f);
  });

  ngOnInit(): void { this.carregar(); }

  carregar(): void {
    this.carregando.set(true);
    this.pedidoService.listarTodos().subscribe({
      next: (page) => { this.pedidos.set(page.content ?? []); this.carregando.set(false); },
      error: () => this.carregando.set(false)
    });
  }

  proximoStatus(status: StatusPedido): { label: string; valor: StatusPedido } | null {
    const mapa: Record<string, { label: string; valor: StatusPedido }> = {
      RECEBIDO: { label: '✓ Confirmar', valor: 'CONFIRMADO' },
      CONFIRMADO: { label: '▶ Preparar', valor: 'EM_PREPARO' },
      EM_PREPARO: { label: '✓ Pronto', valor: 'PRONTO' },
      PRONTO: { label: '🚴 Saiu', valor: 'SAIU_ENTREGA' },
      SAIU_ENTREGA: { label: '✓ Entregue', valor: 'FINALIZADO' }
    };
    return mapa[status] ?? null;
  }

  avancar(p: Pedido, status: StatusPedido): void {
    this.pedidoService.avancarStatus(p.id, status).subscribe(() => this.carregar());
  }

  cancelar(p: Pedido): void {
    const ref = this.dialog.open(CancelarDialog, { width: '400px' });
    ref.afterClosed().subscribe((motivo: string) => {
      if (motivo) this.pedidoService.cancelar(p.id, { motivo }).subscribe(() => this.carregar());
    });
  }

  podeCancelar(s: StatusPedido): boolean { return !['FINALIZADO', 'CANCELADO'].includes(s); }
  labelStatus(s: string): string { return s.replace(/_/g, ' '); }
}
