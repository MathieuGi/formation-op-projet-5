import { Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { form, FormField, pattern, required } from '@angular/forms/signals';
import { Router } from '@angular/router';
import { PostRequest } from '@core/models/requests/post-request.interface';
import { ITopic } from '@core/models/topic.interface';
import { Topic } from '@core/services/topic';
import { Post } from '@feature/post/services/post';
import { MddBackButton } from '@shared/components/mdd-back-button/mdd-back-button';
import { take } from 'rxjs';

type PostFormModel = Omit<PostRequest, 'topic_id'> & {
  topic_id: string;
};

@Component({
  imports: [FormField, MddBackButton],
  selector: 'mdd-post-create',
  styleUrl: './post-create.scss',
  templateUrl: './post-create.html',
})
export class PostCreate implements OnInit {
  private readonly postService = inject(Post);
  private readonly topicService = inject(Topic);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  readonly postModel = signal<PostFormModel>({
    title: '',
    content: '',
    topic_id: '',
  });
  readonly topics = signal<ITopic[]>([]);
  readonly error = signal('');
  readonly postForm = form(this.postModel, (schemaPath) => {
    required(schemaPath.title, { message: 'Le titre est obligatoire' });
    pattern(schemaPath.title, /\S/, {
      message: 'Le titre ne peut pas contenir uniquement des espaces',
    });
    required(schemaPath.content, { message: 'Le contenu est obligatoire' });
    pattern(schemaPath.content, /\S/, {
      message: 'Le contenu ne peut pas contenir uniquement des espaces',
    });
    required(schemaPath.topic_id, { message: 'Le thème est obligatoire' });
  });

  ngOnInit(): void {
    this.topicService
      .all()
      .pipe(takeUntilDestroyed(this.destroyRef), take(1))
      .subscribe({
        next: (topics) => this.topics.set(topics),
        error: () => this.error.set('Impossible de charger les thèmes.'),
      });
  }

  submit(event: Event): void {
    event.preventDefault();
    if (this.postForm().invalid()) {
      return;
    }

    const post = this.postModel();
    this.error.set('');
    this.postService
      .create({
        title: post.title.trim(),
        content: post.content.trim(),
        topic_id: Number(post.topic_id),
      })
      .pipe(takeUntilDestroyed(this.destroyRef), take(1))
      .subscribe({
        next: () => this.router.navigate(['/posts']),
        error: () => this.error.set("Impossible de créer l'article."),
      });
  }
}
