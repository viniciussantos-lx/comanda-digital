import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { PratoService } from '../../../core/services/prato.service';
import { Prato, StatusGeral } from '../../../core/models/models';
import { PratoFormDialog } from './prato-form.dialog';

@Component({
  selector: 'app-pratos',
  standalone: true,
  imports: [
    CommonModule, MatCardModule, MatTableModule, MatButtonModule,
    MatIconModule, MatDialogModule, MatProgressSpinnerModule
  ],
  templateUrl: './pratos.component.html',
  styleUrl: './pratos.component.scss'
})
export class PratosComponent implements OnInit {
  private pratoService = inject(PratoService);
  private dialog = inject(MatDialog);

  pratos = signal<Prato[]>([]);
  carregando = signal(true);
  colunas = ['nome', 'categoria', 'preco', 'foodCost', 'tempo', 'status', 'acoes'];

  ngOnInit(): void { this.carregar(); }

  carregar(): void {
    this.carregando.set(true);
    this.pratoService.listar().subscribe({
      next: (page) => { this.pratos.set(page.content ?? []); this.carregando.set(false); },
      error: () => this.carregando.set(false)
    });
  }

  novo(): void {
    const ref = this.dialog.open(PratoFormDialog, { width: '700px', maxHeight: '90vh', data: null });
    ref.afterClosed().subscribe(salvou => { if (salvou) this.carregar(); });
  }

  editar(prato: Prato): void {
    const ref = this.dialog.open(PratoFormDialog, { width: '700px', maxHeight: '90vh', data: prato });
    ref.afterClosed().subscribe(salvou => { if (salvou) this.carregar(); });
  }

  alterarStatus(prato: Prato, status: StatusGeral): void {
    this.pratoService.alterarStatus(prato.id, status).subscribe(() => this.carregar());
  }

  fcCor(fc?: number): string {
    if (!fc) return '#999';
    return fc > 35 ? '#c62828' : fc > 30 ? '#f57c00' : '#2e7d32';
  }
}
