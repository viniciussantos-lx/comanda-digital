import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatChipsModule } from '@angular/material/chips';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatBadgeModule } from '@angular/material/badge';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { CardapioService } from '../../../core/services/cardapio.service';
import { CarrinhoService } from '../../../core/services/carrinho.service';
import { AuthService } from '../../../core/services/auth.service';
import { Prato } from '../../../core/models/models';
import { AdicionarItemDialog } from './adicionar-item.dialog';
import { CarrinhoDialog } from '../carrinho/carrinho.dialog';

@Component({
  selector: 'app-cardapio',
  standalone: true,
  imports: [
    CommonModule, MatCardModule, MatButtonModule, MatIconModule,
    MatChipsModule, MatToolbarModule, MatBadgeModule, MatDialogModule,
    MatProgressSpinnerModule
  ],
  templateUrl: './cardapio.component.html',
  styleUrl: './cardapio.component.scss'
})
export class CardapioComponent implements OnInit {
  private cardapioService = inject(CardapioService);
  private dialog = inject(MatDialog);
  private router = inject(Router);
  carrinho = inject(CarrinhoService);
  auth = inject(AuthService);

  pratos = signal<Prato[]>([]);
  carregando = signal(true);
  categoriaSelecionada = signal<string>('Todos');

  categorias = computed(() => {
    const cats = new Set(this.pratos().map(p => p.categoria?.nome ?? 'Outros'));
    return ['Todos', ...Array.from(cats)];
  });

  pratosFiltrados = computed(() => {
    const cat = this.categoriaSelecionada();
    if (cat === 'Todos') return this.pratos();
    return this.pratos().filter(p => p.categoria?.nome === cat);
  });

  ngOnInit(): void { this.carregar(); }

  carregar(): void {
    this.carregando.set(true);
    this.cardapioService.listar().subscribe({
      next: (pratos) => { this.pratos.set(pratos); this.carregando.set(false); },
      error: () => this.carregando.set(false)
    });
  }

  emoji(nome: string): string {
    const m: Record<string, string> = { frango:'🍗', salmão:'🐟', espaguete:'🍝', omelete:'🍳', parmeg:'🥩', salada:'🥗' };
    for (const k in m) if (nome.toLowerCase().includes(k)) return m[k];
    return '🍽️';
  }

  fcClasse(fc?: number): string {
    if (!fc) return '';
    return fc <= 30 ? 'fc-ok' : fc <= 35 ? 'fc-warn' : 'fc-bad';
  }

  abrirAdicionar(prato: Prato): void {
    this.dialog.open(AdicionarItemDialog, { data: prato, width: '400px' });
  }

  abrirCarrinho(): void {
    this.dialog.open(CarrinhoDialog, { width: '600px', maxHeight: '90vh' });
  }

  irMeusPedidos(): void { this.router.navigate(['/cliente/meus-pedidos']); }
  sair(): void { this.auth.logout(); this.router.navigate(['/login']); }
}
