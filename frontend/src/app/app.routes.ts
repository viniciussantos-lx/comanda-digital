import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';

export const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },

  // ── AUTENTICAÇÃO ──
  {
    path: 'login',
    loadComponent: () => import('./features/auth/login/login.component').then(m => m.LoginComponent)
  },
  {
    path: 'registro',
    loadComponent: () => import('./features/auth/registro/registro.component').then(m => m.RegistroComponent)
  },

  // ── ÁREA DO CLIENTE ──
  {
    path: 'cliente',
    canActivate: [authGuard, roleGuard(['CLIENTE'])],
    children: [
      { path: 'cardapio', loadComponent: () => import('./features/cliente/cardapio/cardapio.component').then(m => m.CardapioComponent) },
      { path: 'meus-pedidos', loadComponent: () => import('./features/cliente/meus-pedidos/meus-pedidos.component').then(m => m.MeusPedidosComponent) },
      { path: '', redirectTo: 'cardapio', pathMatch: 'full' }
    ]
  },

  // ── ÁREA ADMINISTRATIVA ──
  {
    path: 'admin',
    canActivate: [authGuard, roleGuard(['ADMIN', 'GERENTE', 'COZINHEIRO'])],
    loadComponent: () => import('./features/admin/layout/admin-layout.component').then(m => m.AdminLayoutComponent),
    children: [
      { path: 'dashboard', loadComponent: () => import('./features/admin/dashboard/dashboard.component').then(m => m.DashboardComponent) },
      { path: 'pedidos', loadComponent: () => import('./features/admin/pedidos/pedidos.component').then(m => m.PedidosComponent) },
      { path: 'cozinha', loadComponent: () => import('./features/admin/cozinha/cozinha.component').then(m => m.CozinhaComponent) },
      { path: 'categorias', loadComponent: () => import('./features/admin/categorias/categorias.component').then(m => m.CategoriasComponent), canActivate: [roleGuard(['ADMIN', 'GERENTE'])] },
      { path: 'pratos', loadComponent: () => import('./features/admin/pratos/pratos.component').then(m => m.PratosComponent), canActivate: [roleGuard(['ADMIN', 'GERENTE'])] },
      { path: 'usuarios', loadComponent: () => import('./features/admin/usuarios/usuarios.component').then(m => m.UsuariosComponent), canActivate: [roleGuard(['ADMIN'])] },
      { path: 'ingredientes', loadComponent: () => import('./features/admin/ingredientes/ingredientes.component').then(m => m.IngredientesComponent), canActivate: [roleGuard(['ADMIN', 'GERENTE'])] },
      { path: 'estoque', loadComponent: () => import('./features/admin/estoque/estoque.component').then(m => m.EstoqueComponent), canActivate: [roleGuard(['ADMIN', 'GERENTE'])] },
      { path: 'fornecedores', loadComponent: () => import('./features/admin/fornecedores/fornecedores.component').then(m => m.FornecedoresComponent), canActivate: [roleGuard(['ADMIN', 'GERENTE'])] },
      { path: 'compras', loadComponent: () => import('./features/admin/compras/compras.component').then(m => m.ComprasComponent), canActivate: [roleGuard(['ADMIN', 'GERENTE'])] },
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' }
    ]
  },

  { path: '**', redirectTo: 'login' }
];
