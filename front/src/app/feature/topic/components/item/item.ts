import { Component, input } from '@angular/core';
import { ITopic } from '@core/models/topic.interface';

@Component({
  imports: [],
  selector: 'mdd-item',
  styleUrl: './item.scss',
  templateUrl: './item.html',
})
export class Item {
  topic = input.required<ITopic>();
}
