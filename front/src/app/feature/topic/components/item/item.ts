import { Component, DestroyRef, inject, input, output } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ITopic } from '@core/models/topic.interface';
import { Topic } from '@feature/topic/services/topic';
import { take } from 'rxjs';

@Component({
  imports: [],
  selector: 'mdd-item',
  styleUrl: './item.scss',
  templateUrl: './item.html',
})
export class Item {
  private topicService = inject(Topic);
  private destroyRef = inject(DestroyRef);
  topic = input.required<ITopic>();
  subscribed = output<number>();

  public subscribe() {
    this.topicService
      .subscribe(this.topic())
      .pipe(takeUntilDestroyed(this.destroyRef), take(1))
      .subscribe({
        next: () => this.subscribed.emit(this.topic().id),
      });
  }
}
