import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { IComment } from '@core/models/comment.interface';
import { Observable } from 'rxjs';

@Service()
export class Comment {
  private readonly pathService = '/api/posts';
  private readonly httpClient = inject(HttpClient);

  public all(postId: string): Observable<IComment[]> {
    return this.httpClient.get<IComment[]>(`${this.pathService}/${postId}/comments`);
  }

  public create(postId: string, content: string): Observable<IComment> {
    return this.httpClient.post<IComment>(`${this.pathService}/${postId}/comments`, {
      content,
    });
  }
}
