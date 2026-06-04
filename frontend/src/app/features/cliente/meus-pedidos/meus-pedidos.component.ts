import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { PedidoService } from '../../../core/services/pedido.service';
import { AuthService } from '../../../core/services/auth.service';
import { Pedido, StatusPedido } from '../../../core/models/models';

@Component({
  selector: 'app-meus-pedidos',
  standalone: true,
  imports: [
    CommonModule, MatCardModule, MatButtonModule, MatIconModule,
    MatToolbarModule, MatProgressSpinnerModule
  ],
  templateUrl: './meus-pedidos.component.html',
  styleUrl: './meus-pedidos.component.scss'
})
export class MeusPedidosComponent implements OnInit {
  private pedidoService = inject(PedidoService);
  private router = inject(Router);
  private auth = inject(AuthService);

  pedidos = signal<Pedido[]>([]);
  carregando = signal(true);

  readonly fluxo: StatusPedido[] = ['RECEBIDO', 'CONFIRMADO', 'EM_PREPARO', 'PRONTO', 'SAIU_ENTREGA', 'FINALIZADO'];

  ngOnInit(): void { this.carregar(); }

  carregar(): void {
    this.carregando.set(true);
    this.pedidoService.meusPedidos().subscribe({
      next: (page) => { this.pedidos.set(page.content ?? []); this.carregando.set(false); },
      error: () => this.carregando.set(false)
    });
  }

  indiceStatus(status: StatusPedido): number { return this.fluxo.indexOf(status); }
  labelStatus(s: string): string { return s.replace(/_/g, ' '); }

  voltarCardapio(): void { this.router.navigate(['/cliente/cardapio']); }
  sair(): void { this.auth.logout(); this.router.navigate(['/login']); }
}
