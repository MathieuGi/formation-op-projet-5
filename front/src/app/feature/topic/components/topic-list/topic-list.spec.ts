import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ITopic } from '@core/models/topic.interface';
import { Topic } from '@core/services/topic';
import { of } from 'rxjs';
import { TopicList } from './topic-list';

const topics: ITopic[] = [
  { id: 1, title: 'Frontend', description: 'Frontend development', subscribed: false },
  { id: 2, title: 'Backend', description: 'Backend development', subscribed: true },
];

describe('TopicList', () => {
  let component: TopicList;
  let fixture: ComponentFixture<TopicList>;

  const topicService = {
    all: vi.fn(() => of(topics)),
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TopicList],
      providers: [{ provide: Topic, useValue: topicService }],
    }).compileComponents();

    fixture = TestBed.createComponent(TopicList);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('fetches topics from the service and displays them', () => {
    fixture.detectChanges();

    const subscribeButtons = fixture.nativeElement.querySelectorAll(
      '[data-testid="btn-sub"]',
    ) as NodeListOf<HTMLButtonElement>;
    const alreadySubscribedButtons = fixture.nativeElement.querySelectorAll(
      '[data-testid="btn-already-sub"]',
    ) as NodeListOf<HTMLButtonElement>;

    expect(topicService.all).toHaveBeenCalledOnce();
    expect(component.topics()).toEqual(topics);
    expect(fixture.nativeElement.textContent).toContain('Frontend');
    expect(fixture.nativeElement.textContent).toContain('Backend');
    expect(subscribeButtons).toHaveLength(1);
    expect(alreadySubscribedButtons).toHaveLength(1);
    expect(alreadySubscribedButtons[0].disabled).toBe(true);
  });
});

describe('TopicList integration', () => {
  let component: TopicList;
  let fixture: ComponentFixture<TopicList>;
  let http: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TopicList],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(TopicList);
    component = fixture.componentInstance;
  });

  afterEach(() => {
    http.verify();
  });

  it('loads and displays topics from the API', () => {
    fixture.detectChanges();

    const request = http.expectOne({ method: 'GET', url: '/api/topics' });
    request.flush(topics);
    fixture.detectChanges();

    expect(component.topics()).toEqual(topics);
    expect(fixture.nativeElement.textContent).toContain('Frontend');
    expect(fixture.nativeElement.textContent).toContain('Backend');
  });

  it('marks a topic as subscribed after a successful response', () => {
    fixture.detectChanges();

    const topicsRequest = http.expectOne({ method: 'GET', url: '/api/topics' });
    topicsRequest.flush(topics);
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelectorAll('[data-testid="btn-sub"]')).toHaveLength(1);
    expect(
      fixture.nativeElement.querySelectorAll('[data-testid="btn-already-sub"]'),
    ).toHaveLength(1);

    const subscribeButton = fixture.nativeElement.querySelector(
      '[data-testid="btn-sub"]',
    ) as HTMLButtonElement;
    subscribeButton.click();

    const subscribeRequest = http.expectOne({
      method: 'POST',
      url: '/api/topics/1/subscribe',
    });
    subscribeRequest.flush({ message: 'Topic subscribed' });
    fixture.detectChanges();

    expect(component.topics()[0].subscribed).toBe(true);
    expect(fixture.nativeElement.querySelectorAll('[data-testid="btn-sub"]')).toHaveLength(0);
    expect(
      fixture.nativeElement.querySelectorAll('[data-testid="btn-already-sub"]'),
    ).toHaveLength(2);
  });
});
