import { Component, DestroyRef, inject, OnInit } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { Post } from '@feature/post/services/post';
import { take } from 'rxjs';

@Component({
  imports: [RouterLink],
  selector: 'app-list',
  styleUrl: './list.scss',
  templateUrl: './list.html',
})
export class List implements OnInit {
  private destroyRef = inject(DestroyRef);
  private postService = inject(Post);

  ngOnInit(): void {
    this.postService
      .all()
      .pipe(take(1), takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (res) => console.log(res),
        error: (error) => console.log(error),
      });
  }
}
