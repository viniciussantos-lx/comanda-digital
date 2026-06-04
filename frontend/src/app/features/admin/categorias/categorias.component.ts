import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { CategoriaService } from '../../../core/services/categoria.service';
import { Categoria } from '../../../core/models/models';
import { CategoriaFormDialog } from './categoria-form.dialog';

@Component({
  selector: 'app-categorias',
  standalone: true,
  imports: [
    CommonModule, MatCardModule, MatTableModule, MatButtonModule,
    MatIconModule, MatDialogModule, MatProgressSpinnerModule
  ],
  templateUrl: './categorias.component.html',
  styleUrl: './categorias.component.scss'
})
export class CategoriasComponent implements OnInit {
  private service = inject(CategoriaService);
  private dialog = inject(MatDialog);
  private snack = inject(MatSnackBar);

  categorias = signal<Categoria[]>([]);
  carregando = signal(true);
  colunas = ['ordem', 'nome', 'descricao', 'status', 'acoes'];

  ngOnInit(): void { this.carregar(); }

  carregar(): void {
    this.carregando.set(true);
    this.service.listar().subscribe({
      next: (page) => { this.categorias.set(page.content ?? []); this.carregando.set(false); },
      error: () => this.carregando.set(false)
    });
  }

  novo(): void {
    const ref = this.dialog.open(CategoriaFormDialog, { width: '460px', data: null });
    ref.afterClosed().subscribe(s => { if (s) this.carregar(); });
  }
  editar(c: Categoria): void {
    const ref = this.dialog.open(CategoriaFormDialog, { width: '460px', data: c });
    ref.afterClosed().subscribe(s => { if (s) this.carregar(); });
  }
  inativar(c: Categoria): void {
    if (!confirm(`Inativar a categoria "${c.nome}"?`)) return;
    this.service.inativar(c.id).subscribe(() => {
      this.snack.open('Categoria inativada', 'Fechar', { duration: 2000 });
      this.carregar();
    });
  }
}
