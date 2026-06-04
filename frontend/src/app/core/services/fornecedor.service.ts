import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Fornecedor, FornecedorRequest, Page } from '../models/models';

@Injectable({ providedIn: 'root' })
export class FornecedorService {
  private readonly api = `${environment.apiUrl}/admin/fornecedores`;
  constructor(private http: HttpClient) {}

  listar(): Observable<Page<Fornecedor>> {
    return this.http.get<Page<Fornecedor>>(`${this.api}?size=100`);
  }
  criar(dados: FornecedorRequest): Observable<Fornecedor> { return this.http.post<Fornecedor>(this.api, dados); }
}
