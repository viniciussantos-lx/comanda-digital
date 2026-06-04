// ════════════════════════════════════════════════════
// MODELS — interfaces TypeScript espelhando os DTOs do backend
// ════════════════════════════════════════════════════

export type Perfil = 'ADMIN' | 'GERENTE' | 'COZINHEIRO' | 'CLIENTE';

export type StatusPedido =
  | 'RECEBIDO' | 'CONFIRMADO' | 'EM_PREPARO'
  | 'PRONTO' | 'SAIU_ENTREGA' | 'FINALIZADO' | 'CANCELADO';

export type StatusGeral = 'ATIVO' | 'INATIVO' | 'PAUSADO';
export type StatusCompra = 'RASCUNHO' | 'ENVIADO' | 'RECEBIDO' | 'CANCELADO';

// ── AUTH ──
export interface LoginRequest { email: string; senha: string; }
export interface RegisterRequest {
  nome: string; email: string; senha: string;
  telefone?: string; endereco?: string;
}
export interface LoginResponse {
  token: string; tipo: string;
  usuarioId: number; nome: string; email: string; perfil: Perfil;
}

// ── CATEGORIA ──
export interface Categoria {
  id: number; nome: string; descricao?: string;
  ordem?: number; status: StatusGeral;
}

// ── PRATO ──
export interface Prato {
  id: number; nome: string; descricao?: string; fotoUrl?: string;
  precoVenda: number; tempoPreparoMin?: number;
  status: StatusGeral; categoria?: Categoria;
  foodCostPercent?: number; possuiFichaTecnica?: boolean;
}
export interface PratoRequest {
  nome: string; descricao?: string; fotoUrl?: string;
  precoVenda: number; tempoPreparoMin?: number; categoriaId: number;
}

// ── INGREDIENTE ──
export interface Ingrediente {
  id: number; nome: string; sku?: string; unidadeMedida: string;
  custoUnitario: number; estoqueMinimo: number;
  saldoAtual?: number; alertaEstoqueBaixo?: boolean; status: StatusGeral;
}
export interface IngredienteRequest {
  nome: string; sku?: string; unidadeMedida: string;
  custoUnitario: number; estoqueMinimo: number;
}

// ── FICHA TÉCNICA ──
export interface FichaTecnicaItem {
  id?: number; ingredienteId: number; ingredienteNome?: string;
  quantidade: number; fatorCorrecao: number; custoItem?: number;
}
export interface FichaTecnica {
  id?: number; pratoId: number; pratoNome?: string;
  rendimento: number; modoPreparo?: string;
  custoTotal?: number; foodCostPercent?: number;
  itens: FichaTecnicaItem[];
}
export interface FichaTecnicaRequest {
  pratoId: number; rendimento: number; modoPreparo?: string;
  itens: FichaTecnicaItem[];
}

// ── PEDIDO ──
export interface PedidoItemRequest {
  pratoId: number; quantidade: number; observacoes?: string;
}
export interface PedidoRequest {
  enderecoEntrega: string; observacoes?: string;
  itens: PedidoItemRequest[];
}
export interface PedidoItem {
  id: number; pratoId: number; pratoNome: string;
  quantidade: number; precoUnitario: number;
  subtotal: number; observacoes?: string;
}
export interface Pedido {
  id: number; usuarioId: number; usuarioNome: string; usuarioTelefone?: string;
  status: StatusPedido; valorTotal: number;
  enderecoEntrega?: string; observacoes?: string; motivoCancelamento?: string;
  criadoEm: string; itens: PedidoItem[];
}
export interface CancelamentoRequest { motivo: string; }

// ── FORNECEDOR ──
export interface Fornecedor {
  id: number; razaoSocial: string; cnpj: string;
  telefone?: string; email?: string; status: StatusGeral;
}
export interface FornecedorRequest {
  razaoSocial: string; cnpj: string; telefone?: string; email?: string;
}

// ── COMPRA ──
export interface PedidoCompraItem {
  id?: number; ingredienteId: number; ingredienteNome?: string;
  quantidade: number; precoUnitario: number; subtotal?: number;
}
export interface PedidoCompra {
  id: number; fornecedorId: number; fornecedorNome: string;
  status: StatusCompra; valorTotal: number;
  criadoEm: string; itens: PedidoCompraItem[];
}

// ── ESTOQUE ──
export interface EstoqueMovimentacao {
  id: number; ingredienteId: number; ingredienteNome: string;
  tipo: string; quantidade: number; motivo?: string;
  saldoApos: number; criadoEm: string;
}

// ── DASHBOARD ──
export interface DashboardResumo {
  faturamentoDia: number; totalPedidosDia: number;
  ticketMedio: number; foodCostMedio: number;
  pedidosPendentes: number; alertasEstoque: number;
}
export interface TopPrato {
  pratoId: number; pratoNome: string; totalVendido: number;
}

// ── PAGINAÇÃO (Spring Page) ──
export interface Page<T> {
  content: T[];
  totalElements: number; totalPages: number;
  number: number; size: number;
}

// ── USUÁRIO (gestão administrativa) ──
export interface Usuario {
  id: number; nome: string; email: string;
  telefone?: string; endereco?: string;
  perfil: Perfil; status: StatusGeral;
}
export interface UsuarioRequest {
  nome: string; email: string; senha: string;
  telefone?: string; endereco?: string; perfil: Perfil;
}
export interface CategoriaRequest {
  nome: string; descricao?: string; ordem?: number;
}
