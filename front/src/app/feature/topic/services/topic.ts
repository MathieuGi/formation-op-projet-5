import { HttpClient, HttpResponse } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { IMessageResponse } from '@core/models/responses/message-response.interface';
import { ITopic } from '@core/models/topic.interface';
import { Observable } from 'rxjs';

@Service()
export class Topic {
  private pathService: string = '/api/topics';
  private httpClient = inject(HttpClient);

  public all(): Observable<ITopic[]> {
    return this.httpClient.get<ITopic[]>(this.pathService);
  }

  public subscribe(topic: ITopic): Observable<IMessageResponse> {
    return this.httpClient.post<IMessageResponse>(
      `${this.pathService}/${topic.id}/subscribe`,
      null,
    );
  }
}
