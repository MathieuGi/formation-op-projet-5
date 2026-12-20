import { Component, input, output } from '@angular/core';
import { ITopic } from '@core/models/topic.interface';

@Component({
  imports: [],
  selector: 'mdd-item',
  styleUrl: './item.scss',
  templateUrl: './item.html',
})
export class Item {
  topic = input.required<ITopic>();
  label = input.required<string>();
  disabled = input<boolean>(false);
  onClick = output<ITopic>();

  handleClick() {
    this.onClick.emit(this.topic());
  }
}
