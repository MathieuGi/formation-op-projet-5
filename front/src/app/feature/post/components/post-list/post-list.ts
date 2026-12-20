import { Component, computed, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatIconModule } from '@angular/material/icon';
import { RouterLink } from '@angular/router';
import { IPost } from '@core/models/post.interface';
import { Post } from '@feature/post/services/post';
import { take } from 'rxjs';
import { PostItem } from '../post-item/post-item';

@Component({
  imports: [MatIconModule, RouterLink, PostItem],
  selector: 'mdd-post-list',
  styleUrl: './post-list.scss',
  templateUrl: './post-list.html',
})
export class PostList implements OnInit {
  private destroyRef = inject(DestroyRef);
  private postService = inject(Post);

  public orderByAsc = signal<boolean>(false);
  public posts = signal<IPost[]>([]);
  public orderedPosts = computed(() =>
    [...this.posts()].sort((a, b) => {
      const difference = new Date(a.created_at).getTime() - new Date(b.created_at).getTime();

      return this.orderByAsc() ? difference : -difference;
    }),
  );

  ngOnInit(): void {
    this.postService
      .feed()
      .pipe(take(1), takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (res) => this.posts.set(res),
      });
  }

  toggleOrder() {
    this.orderByAsc.update((value) => !value);
  }
}
