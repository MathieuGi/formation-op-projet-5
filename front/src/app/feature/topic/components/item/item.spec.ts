import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ITopic } from '@core/models/topic.interface';
import { Topic } from '@feature/topic/services/topic';
import { of } from 'rxjs';
import { Item } from './item';

describe('Item', () => {
  let component: Item;
  let fixture: ComponentFixture<Item>;

  const topic: ITopic = {
    id: 1,
    title: 'Frontend',
    description: 'Frontend development',
    subscribed: false,
  };
  const topicService = {
    subscribe: vi.fn(() => of({ status: 200, body: null })),
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Item],
      providers: [{ provide: Topic, useValue: topicService }],
    }).compileComponents();

    fixture = TestBed.createComponent(Item);
    component = fixture.componentInstance;
    fixture.componentRef.setInput('topic', topic);
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('emits the topic id when the service confirms the subscription', () => {
    const subscribed = vi.fn();
    component.subscribed.subscribe(subscribed);

    const button = fixture.nativeElement.querySelector(
      '[data-testid="btn-sub"]',
    ) as HTMLButtonElement;
    button.click();

    expect(topicService.subscribe).toHaveBeenCalledWith(topic);
    expect(subscribed).toHaveBeenCalledWith(topic.id);
  });
});
