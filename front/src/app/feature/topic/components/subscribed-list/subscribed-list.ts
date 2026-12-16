import { Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ITopic } from '@core/models/topic.interface';
import { Topic } from '@feature/topic/services/topic';
import { take } from 'rxjs';
import { Item } from '../item/item';

@Component({
  imports: [Item],
  selector: 'mdd-subscribed-list',
  styleUrl: './subscribed-list.scss',
  templateUrl: './subscribed-list.html',
})
export class SubscribedList implements OnInit {
  topicService = inject(Topic);
  destroyRef = inject(DestroyRef);

  topics = signal<ITopic[]>([]);

  ngOnInit(): void {
    this.getTopics();
  }

  unsubscribe(topic: ITopic) {
    this.topicService
      .unsubscribe(topic)
      .pipe(takeUntilDestroyed(this.destroyRef), take(1))
      .subscribe({
        next: () => this.getTopics(),
      });
  }

  private getTopics() {
    this.topicService
      .allSubscribed()
      .pipe(takeUntilDestroyed(this.destroyRef), take(1))
      .subscribe({
        next: (res) => this.topics.set(res),
      });
  }
}
