import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ITopic } from '@core/models/topic.interface';
import { TopicItem } from './topic-item';

const topicData: ITopic = {
  id: 1,
  title: 'Frontend',
  description: 'Frontend development',
  subscribed: false,
};

describe('TopicItem', () => {
  let fixture: ComponentFixture<TopicItem>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({ imports: [TopicItem] }).compileComponents();
    fixture = TestBed.createComponent(TopicItem);
    fixture.componentRef.setInput('topic', topicData);
    fixture.componentRef.setInput('label', 'Action label');
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('renders the topic and action label', () => {
    expect(fixture.nativeElement.querySelector('[data-testid="title"]').textContent).toContain(
      'Frontend',
    );
    expect(
      fixture.nativeElement.querySelector('[data-testid="topic-action"]').textContent,
    ).toContain('Action label');
  });

  it('disables the action button from the disabled input', () => {
    fixture.componentRef.setInput('disabled', true);
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[data-testid="topic-action"]').disabled).toBe(true);
  });

  it('emits the topic when the action button is clicked', () => {
    let clickedTopic: ITopic | undefined;
    fixture.componentInstance.onClick.subscribe((topic) => (clickedTopic = topic));

    fixture.nativeElement.querySelector('[data-testid="topic-action"]').click();

    expect(clickedTopic).toEqual(topicData);
  });
});
