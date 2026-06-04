import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { PedidoCompra, Page } from '../models/models';

@Injectable({ providedIn: 'root' })
export class CompraService {
  private readonly api = `${environment.apiUrl}/admin/compras`;
  constructor(private http: HttpClient) {}

  listar(): Observable<Page<PedidoCompra>> {
    return this.http.get<Page<PedidoCompra>>(`${this.api}?size=100`);
  }
  enviar(id: number): Observable<PedidoCompra> { return this.http.patch<PedidoCompra>(`${this.api}/${id}/enviar`, {}); }
  receber(id: number): Observable<PedidoCompra> { return this.http.post<PedidoCompra>(`${this.api}/${id}/receber`, {}); }
}
