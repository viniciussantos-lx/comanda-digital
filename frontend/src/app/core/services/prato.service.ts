import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Prato, PratoRequest, StatusGeral, Page } from '../models/models';

@Injectable({ providedIn: 'root' })
export class PratoService {
  private readonly api = `${environment.apiUrl}/admin/pratos`;
  constructor(private http: HttpClient) {}

  listar(): Observable<Page<Prato>> {
    return this.http.get<Page<Prato>>(`${this.api}?size=100&sort=nome,asc`);
  }
  buscar(id: number): Observable<Prato> { return this.http.get<Prato>(`${this.api}/${id}`); }
  criar(dados: PratoRequest): Observable<Prato> { return this.http.post<Prato>(this.api, dados); }
  atualizar(id: number, dados: PratoRequest): Observable<Prato> {
    return this.http.put<Prato>(`${this.api}/${id}`, dados);
  }
  alterarStatus(id: number, status: StatusGeral): Observable<Prato> {
    return this.http.patch<Prato>(`${this.api}/${id}/status?status=${status}`, {});
  }
}
