import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { UsuarioService } from '../../../core/services/usuario.service';
import { Usuario } from '../../../core/models/models';
import { UsuarioFormDialog } from './usuario-form.dialog';

@Component({
  selector: 'app-usuarios',
  standalone: true,
  imports: [
    CommonModule, MatCardModule, MatTableModule, MatButtonModule,
    MatIconModule, MatDialogModule, MatProgressSpinnerModule
  ],
  templateUrl: './usuarios.component.html',
  styleUrl: './usuarios.component.scss'
})
export class UsuariosComponent implements OnInit {
  private service = inject(UsuarioService);
  private dialog = inject(MatDialog);
  private snack = inject(MatSnackBar);

  usuarios = signal<Usuario[]>([]);
  carregando = signal(true);
  colunas = ['nome', 'email', 'telefone', 'perfil', 'status', 'acoes'];

  ngOnInit(): void { this.carregar(); }

  carregar(): void {
    this.carregando.set(true);
    this.service.listar().subscribe({
      next: (lista) => { this.usuarios.set(lista); this.carregando.set(false); },
      error: () => this.carregando.set(false)
    });
  }

  novo(): void {
    const ref = this.dialog.open(UsuarioFormDialog, { width: '520px', data: null });
    ref.afterClosed().subscribe(s => { if (s) this.carregar(); });
  }
  editar(u: Usuario): void {
    const ref = this.dialog.open(UsuarioFormDialog, { width: '520px', data: u });
    ref.afterClosed().subscribe(s => { if (s) this.carregar(); });
  }
  inativar(u: Usuario): void {
    if (!confirm(`Inativar o usuário "${u.nome}"?`)) return;
    this.service.inativar(u.id).subscribe(() => {
      this.snack.open('Usuário inativado', 'Fechar', { duration: 2000 });
      this.carregar();
    });
  }

  perfilCor(p: string): string {
    const m: Record<string, string> = { ADMIN: 'status-cancelado', GERENTE: 'status-confirmado', COZINHEIRO: 'status-em_preparo', CLIENTE: 'status-finalizado' };
    return m[p] ?? 'status-inativo';
  }
}
