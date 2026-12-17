import { Component, DestroyRef, inject, input, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatIconModule } from '@angular/material/icon';
import { IComment } from '@core/models/comment.interface';
import { Comment } from '@feature/post/services/comment';
import { take } from 'rxjs';
import { CommentItem } from '../comment-item/comment-item';

@Component({
  imports: [CommentItem, MatIconModule],
  selector: 'mdd-comment-list',
  styleUrl: './comment-list.scss',
  templateUrl: './comment-list.html',
})
export class CommentList implements OnInit {
  private static readonly MIN_CONTENT_LENGTH = 4;
  private static readonly MAX_CONTENT_LENGTH = 2500;

  private readonly commentService = inject(Comment);
  private readonly destroyRef = inject(DestroyRef);

  readonly postId = input.required<string>();
  readonly comments = signal<IComment[]>([]);
  readonly content = signal('');
  readonly error = signal('');

  ngOnInit(): void {
    this.commentService
      .all(this.postId())
      .pipe(takeUntilDestroyed(this.destroyRef), take(1))
      .subscribe({
        next: (comments) => this.comments.set(comments),
        error: () => this.error.set('Impossible de charger les commentaires.'),
      });
  }

  onContentChange(event: Event): void {
    this.content.set((event.target as HTMLTextAreaElement).value);
    this.error.set('');
  }

  submit(event: Event): void {
    event.preventDefault();
    const content = this.content().trim();
    if (
      content.length < CommentList.MIN_CONTENT_LENGTH ||
      content.length > CommentList.MAX_CONTENT_LENGTH
    ) {
      this.error.set(
        `Le commentaire doit contenir entre ${CommentList.MIN_CONTENT_LENGTH} et ${CommentList.MAX_CONTENT_LENGTH} caractères.`,
      );
      return;
    }

    this.error.set('');
    this.commentService
      .create(this.postId(), content)
      .pipe(takeUntilDestroyed(this.destroyRef), take(1))
      .subscribe({
        next: (comment) => {
          this.comments.update((comments) => [...comments, comment]);
          this.content.set('');
        },
        error: () => this.error.set("Impossible d'envoyer le commentaire."),
      });
  }
}
