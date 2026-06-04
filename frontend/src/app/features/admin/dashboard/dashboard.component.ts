import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { BaseChartDirective } from 'ng2-charts';
import { ChartConfiguration } from 'chart.js';
import { forkJoin } from 'rxjs';
import { DashboardService } from '../../../core/services/dashboard.service';
import { EstoqueService } from '../../../core/services/estoque.service';
import { DashboardResumo, TopPrato, Ingrediente } from '../../../core/models/models';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, MatCardModule, MatIconModule, MatProgressSpinnerModule, BaseChartDirective],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss'
})
export class DashboardComponent implements OnInit {
  private dashboardService = inject(DashboardService);
  private estoqueService = inject(EstoqueService);

  resumo = signal<DashboardResumo | null>(null);
  alertas = signal<Ingrediente[]>([]);
  carregando = signal(true);
  hoje = new Date();

  // Configuração do gráfico Chart.js (top pratos)
  barChartData = signal<ChartConfiguration<'bar'>['data']>({ labels: [], datasets: [] });
  barChartOptions: ChartConfiguration<'bar'>['options'] = {
    responsive: true, maintainAspectRatio: false,
    plugins: { legend: { display: false } },
    scales: { y: { beginAtZero: true } }
  };

  ngOnInit(): void {
    forkJoin({
      resumo: this.dashboardService.resumo(),
      top: this.dashboardService.topPratos(),
      alertas: this.estoqueService.alertas()
    }).subscribe({
      next: ({ resumo, top, alertas }) => {
        this.resumo.set(resumo);
        this.alertas.set(alertas);
        this.montarGrafico(top);
        this.carregando.set(false);
      },
      error: () => this.carregando.set(false)
    });
  }

  private montarGrafico(top: TopPrato[]): void {
    this.barChartData.set({
      labels: top.map(p => p.pratoNome),
      datasets: [{
        data: top.map(p => p.totalVendido),
        label: 'Vendidos',
        backgroundColor: '#ff5722',
        borderRadius: 6
      }]
    });
  }
}
