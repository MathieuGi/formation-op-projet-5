import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';
import { IPost as IPost } from '@core/models/post.interface';

@Service()
export class Post {
  private pathService: string = '/api/posts';
  private httpClient: HttpClient = inject(HttpClient);

  public all(): Observable<IPost[]> {
    return this.httpClient.get<IPost[]>(this.pathService);
  }

  public getById(id: string): Observable<IPost> {
    return this.httpClient.get<IPost>(`${this.pathService}/${id}`);
  }
}
