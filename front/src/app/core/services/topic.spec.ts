import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ITopic } from '@core/models/topic.interface';
import { Topic } from './topic';

describe('Topic', () => {
  let service: Topic;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });

    service = TestBed.inject(Topic);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
  });

  it('loads all topics', () => {
    const topics: ITopic[] = [
      { id: 1, title: 'Frontend', description: 'Frontend development', subscribed: false },
    ];
    let result: ITopic[] | undefined;

    service.all().subscribe((response) => (result = response));

    const request = http.expectOne({ method: 'GET', url: '/api/topics' });
    request.flush(topics);

    expect(result).toEqual(topics);
  });
});
