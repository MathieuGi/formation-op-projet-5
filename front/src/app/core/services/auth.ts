import { HttpClient } from '@angular/common/http';
import { inject, Injectable, Service } from '@angular/core';
import { LoginRequest } from '@core/models/requests/login-request.interface';
import { RegisterRequest } from '@core/models/requests/register-request.interface';
import { AuthResponse } from '@core/models/responses/auth-response.interface';
import { Observable, of } from 'rxjs';

@Service()
export class Auth {
  private pathService: string = '/api/auth';
  private http: HttpClient = inject(HttpClient);

  register(request: RegisterRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.pathService}/register`, request);
  }

  login(request: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.pathService}/login`, request);
  }
}
