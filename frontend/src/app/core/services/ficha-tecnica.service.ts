import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { FichaTecnica, FichaTecnicaRequest } from '../models/models';

@Injectable({ providedIn: 'root' })
export class FichaTecnicaService {
  private readonly api = `${environment.apiUrl}/admin/fichas-tecnicas`;
  constructor(private http: HttpClient) {}

  salvar(dados: FichaTecnicaRequest): Observable<FichaTecnica> {
    return this.http.post<FichaTecnica>(this.api, dados);
  }
  atualizar(pratoId: number, dados: FichaTecnicaRequest): Observable<FichaTecnica> {
    return this.http.put<FichaTecnica>(`${this.api}/prato/${pratoId}`, dados);
  }
  buscarPorPrato(pratoId: number): Observable<FichaTecnica> {
    return this.http.get<FichaTecnica>(`${this.api}/prato/${pratoId}`);
  }
}
