import { Component } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ITopic } from '@core/models/topic.interface';
import { TopicItem } from './topic-item';

const topicData: ITopic = {
  id: 1,
  title: 'Frontend',
  description: 'Frontend development',
  subscribed: false,
};

@Component({
  imports: [TopicItem],
  template: `
    <mdd-topic-item [topic]="topic">
      <button data-testid="projected-action">Action</button>
    </mdd-topic-item>
  `,
})
class ItemHost {
  topic = topicData;
}

describe('TopicItem', () => {
  let fixture: ComponentFixture<ItemHost>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({ imports: [ItemHost] }).compileComponents();
    fixture = TestBed.createComponent(ItemHost);
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('renders the topic and projected action content', () => {
    expect(fixture.nativeElement.querySelector('[data-testid="title"]').textContent).toContain(
      'Frontend',
    );
    expect(
      fixture.nativeElement.querySelector('[data-testid="projected-action"]'),
    ).not.toBeNull();
  });
});
