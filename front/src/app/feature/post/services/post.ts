import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { IPost } from '@core/models/post.interface';
import { PostRequest } from '@core/models/requests/post-request.interface';
import { IMessageResponse } from '@core/models/responses/message-response.interface';
import { Observable } from 'rxjs';

@Service()
export class Post {
  private pathService: string = '/api/posts';
  private httpClient: HttpClient = inject(HttpClient);

  public all(): Observable<IPost[]> {
    return this.httpClient.get<IPost[]>(this.pathService);
  }

  public feed(): Observable<IPost[]> {
    return this.httpClient.get<IPost[]>(`${this.pathService}/feed`);
  }

  public getById(id: string): Observable<IPost> {
    return this.httpClient.get<IPost>(`${this.pathService}/${id}`);
  }

  public create(post: PostRequest): Observable<IMessageResponse> {
    return this.httpClient.post<IMessageResponse>(this.pathService, post);
  }
}
