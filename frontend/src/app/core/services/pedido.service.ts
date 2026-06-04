import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Pedido, PedidoRequest, CancelamentoRequest, StatusPedido, Page } from '../models/models';

@Injectable({ providedIn: 'root' })
export class PedidoService {
  private readonly api = environment.apiUrl;
  constructor(private http: HttpClient) {}

  // Cliente
  criar(dados: PedidoRequest): Observable<Pedido> {
    return this.http.post<Pedido>(`${this.api}/pedidos`, dados);
  }
  meusPedidos(): Observable<Page<Pedido>> {
    return this.http.get<Page<Pedido>>(`${this.api}/pedidos/meus?size=50&sort=criadoEm,desc`);
  }
  status(id: number): Observable<{ status: StatusPedido }> {
    return this.http.get<{ status: StatusPedido }>(`${this.api}/pedidos/${id}/status`);
  }

  // Admin / Staff
  listarTodos(): Observable<Page<Pedido>> {
    return this.http.get<Page<Pedido>>(`${this.api}/admin/pedidos?size=100&sort=criadoEm,desc`);
  }
  buscar(id: number): Observable<Pedido> {
    return this.http.get<Pedido>(`${this.api}/admin/pedidos/${id}`);
  }
  avancarStatus(id: number, novoStatus: StatusPedido): Observable<Pedido> {
    return this.http.patch<Pedido>(`${this.api}/admin/pedidos/${id}/status?novoStatus=${novoStatus}`, {});
  }
  cancelar(id: number, dados: CancelamentoRequest): Observable<Pedido> {
    return this.http.patch<Pedido>(`${this.api}/admin/pedidos/${id}/cancelar`, dados);
  }
}
