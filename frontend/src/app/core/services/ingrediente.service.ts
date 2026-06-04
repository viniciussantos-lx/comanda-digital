import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Ingrediente, IngredienteRequest, Page } from '../models/models';

@Injectable({ providedIn: 'root' })
export class IngredienteService {
  private readonly api = `${environment.apiUrl}/admin/ingredientes`;
  constructor(private http: HttpClient) {}

  listar(): Observable<Page<Ingrediente>> {
    return this.http.get<Page<Ingrediente>>(`${this.api}?size=200&sort=nome,asc`);
  }
  buscar(id: number): Observable<Ingrediente> { return this.http.get<Ingrediente>(`${this.api}/${id}`); }
  criar(dados: IngredienteRequest): Observable<Ingrediente> { return this.http.post<Ingrediente>(this.api, dados); }
  atualizar(id: number, dados: IngredienteRequest): Observable<Ingrediente> {
    return this.http.put<Ingrediente>(`${this.api}/${id}`, dados);
  }
}
