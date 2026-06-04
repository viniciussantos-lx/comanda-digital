import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterOutlet, RouterLink, RouterLinkActive, Router } from '@angular/router';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatListModule } from '@angular/material/list';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { AuthService } from '../../../core/services/auth.service';
import { Perfil } from '../../../core/models/models';

interface MenuItem { rota: string; icone: string; label: string; perfis: Perfil[]; }

@Component({
  selector: 'app-admin-layout',
  standalone: true,
  imports: [
    CommonModule, RouterOutlet, RouterLink, RouterLinkActive,
    MatSidenavModule, MatListModule, MatToolbarModule, MatIconModule, MatButtonModule
  ],
  templateUrl: './admin-layout.component.html',
  styleUrl: './admin-layout.component.scss'
})
export class AdminLayoutComponent {
  auth = inject(AuthService);
  private router = inject(Router);

  private todosItens: MenuItem[] = [
    { rota: 'dashboard', icone: 'dashboard', label: 'Dashboard', perfis: ['ADMIN','GERENTE','COZINHEIRO'] },
    { rota: 'pedidos', icone: 'receipt_long', label: 'Pedidos', perfis: ['ADMIN','GERENTE','COZINHEIRO'] },
    { rota: 'cozinha', icone: 'restaurant', label: 'Cozinha', perfis: ['ADMIN','GERENTE','COZINHEIRO'] },
    { rota: 'categorias', icone: 'category', label: 'Categorias', perfis: ['ADMIN','GERENTE'] },
    { rota: 'pratos', icone: 'lunch_dining', label: 'Pratos & Fichas', perfis: ['ADMIN','GERENTE'] },
    { rota: 'ingredientes', icone: 'eco', label: 'Ingredientes', perfis: ['ADMIN','GERENTE'] },
    { rota: 'estoque', icone: 'inventory_2', label: 'Estoque', perfis: ['ADMIN','GERENTE'] },
    { rota: 'fornecedores', icone: 'store', label: 'Fornecedores', perfis: ['ADMIN','GERENTE'] },
    { rota: 'compras', icone: 'shopping_cart', label: 'Compras', perfis: ['ADMIN','GERENTE'] },
    { rota: 'usuarios', icone: 'manage_accounts', label: 'Usuários', perfis: ['ADMIN'] },
  ];

  // Filtra menu conforme perfil do usuário logado
  get menu(): MenuItem[] {
    return this.todosItens.filter(i => this.auth.temPerfil(i.perfis));
  }

  sair(): void { this.auth.logout(); this.router.navigate(['/login']); }
}
