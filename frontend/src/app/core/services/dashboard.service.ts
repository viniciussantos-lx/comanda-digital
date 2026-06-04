import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { DashboardResumo, TopPrato } from '../models/models';

@Injectable({ providedIn: 'root' })
export class DashboardService {
  private readonly api = `${environment.apiUrl}/admin/dashboard`;
  constructor(private http: HttpClient) {}

  resumo(): Observable<DashboardResumo> { return this.http.get<DashboardResumo>(`${this.api}/resumo`); }
  topPratos(): Observable<TopPrato[]> { return this.http.get<TopPrato[]>(`${this.api}/top-pratos`); }
}
