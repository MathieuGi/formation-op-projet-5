import { CommonModule } from '@angular/common';
import { Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ITopic } from '@core/models/topic.interface';
import { Topic } from '@core/services/topic';
import { take } from 'rxjs';
import { TopicItem } from '../topic-item/topic-item';

@Component({
  imports: [CommonModule, TopicItem],
  selector: 'mdd-topic-list',
  styleUrl: './topic-list.scss',
  templateUrl: './topic-list.html',
})
export class TopicList implements OnInit {
  topicService = inject(Topic);
  destroyRef = inject(DestroyRef);

  topics = signal<ITopic[]>([]);

  ngOnInit(): void {
    this.topicService
      .all()
      .pipe(takeUntilDestroyed(this.destroyRef), take(1))
      .subscribe({
        next: (res) => this.topics.set(res),
      });
  }

  subscribe(topic: ITopic) {
    this.topicService
      .subscribe(topic)
      .pipe(takeUntilDestroyed(this.destroyRef), take(1))
      .subscribe({
        next: () => this.onTopicSubscribed(topic.id),
      });
  }

  onTopicSubscribed(topicId: number): void {
    this.topics.update((topics) =>
      topics.map((topic) => (topic.id === topicId ? { ...topic, subscribed: true } : topic)),
    );
  }
}
