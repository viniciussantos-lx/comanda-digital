import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { IngredienteService } from '../../../core/services/ingrediente.service';
import { Ingrediente } from '../../../core/models/models';
import { IngredienteFormDialog } from './ingrediente-form.dialog';

@Component({
  selector: 'app-ingredientes',
  standalone: true,
  imports: [
    CommonModule, MatCardModule, MatTableModule, MatButtonModule,
    MatIconModule, MatDialogModule, MatProgressSpinnerModule
  ],
  templateUrl: './ingredientes.component.html',
  styleUrl: './ingredientes.component.scss'
})
export class IngredientesComponent implements OnInit {
  private ingredienteService = inject(IngredienteService);
  private dialog = inject(MatDialog);

  ingredientes = signal<Ingrediente[]>([]);
  carregando = signal(true);
  colunas = ['nome', 'sku', 'unidade', 'custo', 'minimo', 'status', 'acoes'];

  ngOnInit(): void { this.carregar(); }

  carregar(): void {
    this.carregando.set(true);
    this.ingredienteService.listar().subscribe({
      next: (page) => { this.ingredientes.set(page.content ?? []); this.carregando.set(false); },
      error: () => this.carregando.set(false)
    });
  }

  novo(): void {
    const ref = this.dialog.open(IngredienteFormDialog, { width: '480px', data: null });
    ref.afterClosed().subscribe(s => { if (s) this.carregar(); });
  }
  editar(ing: Ingrediente): void {
    const ref = this.dialog.open(IngredienteFormDialog, { width: '480px', data: ing });
    ref.afterClosed().subscribe(s => { if (s) this.carregar(); });
  }
}
