import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ITopic } from '@core/models/topic.interface';
import { Topic } from '@core/services/topic';
import { of } from 'rxjs';
import { SubscribedList } from './subscribed-list';

const topics: ITopic[] = [
  { id: 1, title: 'Frontend', description: 'Frontend development', subscribed: true },
  { id: 2, title: 'Backend', description: 'Backend development', subscribed: true },
];

describe('SubscribedList', () => {
  let component: SubscribedList;
  let fixture: ComponentFixture<SubscribedList>;

  const topicService = {
    allSubscribed: vi.fn(() => of(topics)),
    unsubscribe: vi.fn(() => of({ message: 'Topic unsubscribed' })),
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SubscribedList],
      providers: [{ provide: Topic, useValue: topicService }],
    }).compileComponents();

    fixture = TestBed.createComponent(SubscribedList);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('fetches subscribed topics and displays them', () => {
    fixture.detectChanges();

    expect(topicService.allSubscribed).toHaveBeenCalledOnce();
    expect(component.topics()).toEqual(topics);
    expect(fixture.nativeElement.textContent).toContain('Frontend');
    expect(fixture.nativeElement.textContent).toContain('Backend');
    expect(fixture.nativeElement.querySelectorAll('[data-testid="topic-action"]')).toHaveLength(2);
  });

  it('unsubscribes from a topic and reloads the subscribed topics', () => {
    fixture.detectChanges();

    const unsubscribeButton = fixture.nativeElement.querySelector(
      '[data-testid="topic-action"]',
    ) as HTMLButtonElement;
    unsubscribeButton.click();

    expect(topicService.unsubscribe).toHaveBeenCalledWith(topics[0]);
    expect(topicService.allSubscribed).toHaveBeenCalledTimes(2);
  });
});

describe('SubscribedList integration', () => {
  let component: SubscribedList;
  let fixture: ComponentFixture<SubscribedList>;
  let http: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SubscribedList],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(SubscribedList);
    component = fixture.componentInstance;
  });

  afterEach(() => {
    http.verify();
  });

  it('loads and displays subscribed topics from the API', () => {
    fixture.detectChanges();

    const request = http.expectOne({ method: 'GET', url: '/api/topics/subscribed' });
    request.flush(topics);
    fixture.detectChanges();

    expect(component.topics()).toEqual(topics);
    expect(fixture.nativeElement.textContent).toContain('Frontend');
    expect(fixture.nativeElement.textContent).toContain('Backend');
  });

  it('unsubscribes from a topic and reloads the list', () => {
    fixture.detectChanges();

    const topicsRequest = http.expectOne({ method: 'GET', url: '/api/topics/subscribed' });
    topicsRequest.flush(topics);
    fixture.detectChanges();

    const unsubscribeButton = fixture.nativeElement.querySelector(
      '[data-testid="topic-action"]',
    ) as HTMLButtonElement;
    unsubscribeButton.click();

    const unsubscribeRequest = http.expectOne({
      method: 'DELETE',
      url: '/api/topics/1/subscribe',
    });
    unsubscribeRequest.flush({ message: 'Topic unsubscribed' });

    const reloadRequest = http.expectOne({ method: 'GET', url: '/api/topics/subscribed' });
    reloadRequest.flush([topics[1]]);
    fixture.detectChanges();

    expect(component.topics()).toEqual([topics[1]]);
    expect(fixture.nativeElement.textContent).not.toContain('Frontend');
    expect(fixture.nativeElement.textContent).toContain('Backend');
    expect(fixture.nativeElement.querySelectorAll('[data-testid="topic-action"]')).toHaveLength(1);
  });
});
