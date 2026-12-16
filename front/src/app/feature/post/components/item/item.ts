import { DatePipe, SlicePipe } from '@angular/common';
import { Component, input } from '@angular/core';
import { IPost } from '@core/models/post.interface';

@Component({
  imports: [DatePipe, SlicePipe],
  selector: 'mdd-item',
  styleUrl: './item.scss',
  templateUrl: './item.html',
})
export class Item {
  post = input.required<IPost>();
}
