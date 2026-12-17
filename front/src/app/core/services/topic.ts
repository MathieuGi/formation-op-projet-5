import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { ITopic } from '@core/models/topic.interface';
import { IMessageResponse } from '@core/models/responses/message-response.interface';
import { Observable } from 'rxjs';

@Service()
export class Topic {
  private readonly pathService = '/api/topics';
  private readonly httpClient = inject(HttpClient);

  public all(): Observable<ITopic[]> {
    return this.httpClient.get<ITopic[]>(this.pathService);
  }

  public allSubscribed(): Observable<ITopic[]> {
    return this.httpClient.get<ITopic[]>(`${this.pathService}/subscribed`);
  }

  public subscribe(topic: ITopic): Observable<IMessageResponse> {
    return this.httpClient.post<IMessageResponse>(
      `${this.pathService}/${topic.id}/subscribe`,
      null,
    );
  }

  public unsubscribe(topic: ITopic): Observable<IMessageResponse> {
    return this.httpClient.delete<IMessageResponse>(`${this.pathService}/${topic.id}/subscribe`);
  }
}
