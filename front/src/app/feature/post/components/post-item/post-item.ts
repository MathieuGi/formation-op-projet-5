import { DatePipe, SlicePipe } from '@angular/common';
import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { IPost } from '@core/models/post.interface';

@Component({
  imports: [DatePipe, SlicePipe, RouterLink],
  selector: 'mdd-post-item',
  styleUrl: './post-item.scss',
  templateUrl: './post-item.html',
})
export class PostItem {
  post = input.required<IPost>();
}
