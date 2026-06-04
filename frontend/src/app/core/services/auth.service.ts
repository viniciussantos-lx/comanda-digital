import { Injectable, signal, computed } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { LoginRequest, RegisterRequest, LoginResponse, Perfil } from '../models/models';

const TOKEN_KEY = 'comanda_token';
const USER_KEY = 'comanda_user';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly api = `${environment.apiUrl}/auth`;

  // Signals para estado reativo de autenticação
  private _usuario = signal<LoginResponse | null>(this.carregarUsuario());
  usuario = this._usuario.asReadonly();
  isLogado = computed(() => this._usuario() !== null);
  perfil = computed<Perfil | null>(() => this._usuario()?.perfil ?? null);

  constructor(private http: HttpClient) {}

  login(dados: LoginRequest): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${this.api}/login`, dados).pipe(
      tap((resp) => this.salvarSessao(resp))
    );
  }

  registrar(dados: RegisterRequest): Observable<any> {
    return this.http.post(`${this.api}/register`, dados);
  }

  logout(): void {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    this._usuario.set(null);
  }

  getToken(): string | null {
    return localStorage.getItem(TOKEN_KEY);
  }

  temPerfil(perfis: Perfil[]): boolean {
    const p = this.perfil();
    return p !== null && perfis.includes(p);
  }

  private salvarSessao(resp: LoginResponse): void {
    localStorage.setItem(TOKEN_KEY, resp.token);
    localStorage.setItem(USER_KEY, JSON.stringify(resp));
    this._usuario.set(resp);
  }

  private carregarUsuario(): LoginResponse | null {
    const raw = localStorage.getItem(USER_KEY);
    return raw ? JSON.parse(raw) : null;
  }
}
