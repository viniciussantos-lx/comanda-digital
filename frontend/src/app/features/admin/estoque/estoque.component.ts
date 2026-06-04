import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { forkJoin } from 'rxjs';
import { EstoqueService } from '../../../core/services/estoque.service';
import { Ingrediente } from '../../../core/models/models';

@Component({
  selector: 'app-estoque',
  standalone: true,
  imports: [CommonModule, MatCardModule, MatIconModule, MatProgressBarModule, MatProgressSpinnerModule],
  templateUrl: './estoque.component.html',
  styleUrl: './estoque.component.scss'
})
export class EstoqueComponent implements OnInit {
  private estoqueService = inject(EstoqueService);

  saldo = signal<Ingrediente[]>([]);
  alertas = signal<Ingrediente[]>([]);
  carregando = signal(true);
  maxSaldo = signal(1);

  ngOnInit(): void {
    forkJoin({ saldo: this.estoqueService.saldo(), alertas: this.estoqueService.alertas() }).subscribe({
      next: ({ saldo, alertas }) => {
        this.saldo.set(saldo);
        this.alertas.set(alertas);
        this.maxSaldo.set(Math.max(...saldo.map(i => i.saldoAtual ?? 0), 1));
        this.carregando.set(false);
      },
      error: () => this.carregando.set(false)
    });
  }

  pct(i: Ingrediente): number { return Math.min(((i.saldoAtual ?? 0) / this.maxSaldo()) * 100, 100); }
  cor(i: Ingrediente): string {
    if (!i.alertaEstoqueBaixo) return 'primary';
    return (i.saldoAtual ?? 0) <= 0 ? 'warn' : 'accent';
  }
}
