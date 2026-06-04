import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Categoria, CategoriaRequest, Page } from '../models/models';

@Injectable({ providedIn: 'root' })
export class CategoriaService {
  private readonly api = `${environment.apiUrl}/admin/categorias`;
  constructor(private http: HttpClient) {}

  listarPublico(): Observable<Categoria[]> { return this.http.get<Categoria[]>(`${this.api}/publico`); }
  listar(): Observable<Page<Categoria>> { return this.http.get<Page<Categoria>>(`${this.api}?size=100&sort=ordem,asc`); }
  buscar(id: number): Observable<Categoria> { return this.http.get<Categoria>(`${this.api}/${id}`); }
  criar(dados: CategoriaRequest): Observable<Categoria> { return this.http.post<Categoria>(this.api, dados); }
  atualizar(id: number, dados: CategoriaRequest): Observable<Categoria> { return this.http.put<Categoria>(`${this.api}/${id}`, dados); }
  inativar(id: number): Observable<void> { return this.http.delete<void>(`${this.api}/${id}`); }
}
