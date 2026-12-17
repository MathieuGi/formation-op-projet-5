import { Component, input } from '@angular/core';
import { IComment } from '@core/models/comment.interface';

@Component({
  selector: 'mdd-comment-item',
  styleUrl: './comment-item.scss',
  templateUrl: './comment-item.html',
})
export class CommentItem {
  readonly comment = input.required<IComment>();
}
