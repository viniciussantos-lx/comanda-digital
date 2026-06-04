import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatTableModule } from '@angular/material/table';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { FornecedorService } from '../../../core/services/fornecedor.service';
import { Fornecedor } from '../../../core/models/models';

@Component({
  selector: 'app-fornecedores',
  standalone: true,
  imports: [CommonModule, MatCardModule, MatTableModule, MatProgressSpinnerModule],
  templateUrl: './fornecedores.component.html'
})
export class FornecedoresComponent implements OnInit {
  private service = inject(FornecedorService);
  fornecedores = signal<Fornecedor[]>([]);
  carregando = signal(true);
  colunas = ['razao', 'cnpj', 'telefone', 'email', 'status'];

  ngOnInit(): void {
    this.service.listar().subscribe({
      next: (page) => { this.fornecedores.set(page.content ?? []); this.carregando.set(false); },
      error: () => this.carregando.set(false)
    });
  }

  fmtCnpj(c: string): string {
    return c?.replace(/(\d{2})(\d{3})(\d{3})(\d{4})(\d{2})/, '$1.$2.$3/$4-$5') ?? '–';
  }
}
