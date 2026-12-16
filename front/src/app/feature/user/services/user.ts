import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { AuthResponse } from '@core/models/responses/auth-response.interface';
import { IUser } from '@core/models/user.interface';
import { Observable } from 'rxjs';

@Service()
export class User {
  private pathService: string = '/api/user';
  private httpClient: HttpClient = inject(HttpClient);

  public me(): Observable<IUser> {
    return this.httpClient.get<IUser>(this.pathService);
  }

  public update(user: IUser): Observable<AuthResponse> {
    return this.httpClient.put<AuthResponse>(this.pathService, user);
  }
}
