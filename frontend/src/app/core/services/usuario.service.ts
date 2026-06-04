import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Usuario, UsuarioRequest } from '../models/models';

@Injectable({ providedIn: 'root' })
export class UsuarioService {
  private readonly api = `${environment.apiUrl}/usuarios`;
  constructor(private http: HttpClient) {}

  listar(): Observable<Usuario[]> { return this.http.get<Usuario[]>(this.api); }
  buscar(id: number): Observable<Usuario> { return this.http.get<Usuario>(`${this.api}/${id}`); }
  criar(dados: UsuarioRequest): Observable<Usuario> { return this.http.post<Usuario>(this.api, dados); }
  atualizar(id: number, dados: UsuarioRequest): Observable<Usuario> { return this.http.put<Usuario>(`${this.api}/${id}`, dados); }
  inativar(id: number): Observable<void> { return this.http.delete<void>(`${this.api}/${id}`); }
}
