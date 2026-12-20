import { Component, input, output } from '@angular/core';
import { ITopic } from '@core/models/topic.interface';

@Component({
  imports: [],
  selector: 'mdd-topic-item',
  styleUrl: './topic-item.scss',
  templateUrl: './topic-item.html',
})
export class TopicItem {
  topic = input.required<ITopic>();
  label = input.required<string>();
  disabled = input<boolean>(false);
  onClick = output<ITopic>();

  handleClick() {
    this.onClick.emit(this.topic());
  }
}
