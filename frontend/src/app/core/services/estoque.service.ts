import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Ingrediente } from '../models/models';

@Injectable({ providedIn: 'root' })
export class EstoqueService {
  private readonly api = `${environment.apiUrl}/admin/estoque`;
  constructor(private http: HttpClient) {}

  saldo(): Observable<Ingrediente[]> { return this.http.get<Ingrediente[]>(`${this.api}/saldo`); }
  alertas(): Observable<Ingrediente[]> { return this.http.get<Ingrediente[]>(`${this.api}/alertas`); }
}
