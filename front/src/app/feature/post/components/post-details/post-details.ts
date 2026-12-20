import { DatePipe } from '@angular/common';
import { Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute } from '@angular/router';
import { IPost } from '@core/models/post.interface';
import { Post } from '@feature/post/services/post';
import { MddBackButton } from '@shared/components/mdd-back-button/mdd-back-button';
import { take } from 'rxjs';
import { CommentList } from '../comment-list/comment-list';

@Component({
  imports: [CommentList, DatePipe, MddBackButton],
  selector: 'mdd-post-details',
  styleUrl: './post-details.scss',
  templateUrl: './post-details.html',
})
export class PostDetails implements OnInit {
  private postService = inject(Post);
  private activatedRoute = inject(ActivatedRoute);
  private destroyRef = inject(DestroyRef);

  readonly postId = this.activatedRoute.snapshot.paramMap.get('id');

  post = signal<IPost | undefined>(undefined);

  ngOnInit(): void {
    if (this.postId) {
      this.postService
        .getById(this.postId)
        .pipe(takeUntilDestroyed(this.destroyRef), take(1))
        .subscribe({
          next: (res) => this.post.set(res),
        });
    }
  }
}
