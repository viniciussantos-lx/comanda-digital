import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Prato } from '../models/models';

@Injectable({ providedIn: 'root' })
export class CardapioService {
  private readonly api = `${environment.apiUrl}/cardapio`;
  constructor(private http: HttpClient) {}

  listar(): Observable<Prato[]> { return this.http.get<Prato[]>(this.api); }
  buscar(id: number): Observable<Prato> { return this.http.get<Prato>(`${this.api}/${id}`); }
}
