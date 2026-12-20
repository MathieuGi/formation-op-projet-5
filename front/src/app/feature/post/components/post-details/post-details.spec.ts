import { Component, input } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { provideRouter } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { IPost } from '@core/models/post.interface';
import { Post } from '@feature/post/services/post';
import { MddBackButton } from '@shared/components/mdd-back-button/mdd-back-button';
import { of } from 'rxjs';
import { CommentList } from '../comment-list/comment-list';
import { PostDetails } from './post-details';

@Component({
  selector: 'mdd-comment-list',
  template: '',
})
class CommentListStub {
  readonly postId = input.required<string>();
}

describe('PostDetails', () => {
  let harness: RouterTestingHarness;
  const post: IPost = {
    id: 42,
    title: 'Post title',
    content: 'Post content',
    author_name: 'test-user',
    topic_title: 'Frontend',
    created_at: new Date(2024, 5, 7),
  };
  const postService = {
    getById: vi.fn(() => of(post)),
  };

  beforeEach(async () => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([{ path: 'posts/:id/details', component: PostDetails }]),
        { provide: Post, useValue: postService },
      ],
    }).overrideComponent(PostDetails, {
      remove: { imports: [CommentList] },
      add: { imports: [CommentListStub] },
    });
    await TestBed.compileComponents();

    harness = await RouterTestingHarness.create('/posts/42/details');
  });

  it('should create', () => {
    expect(harness.routeDebugElement?.componentInstance).toBeInstanceOf(PostDetails);
  });

  it('loads the post identified by the route', () => {
    const component = harness.routeDebugElement?.componentInstance as PostDetails;

    expect(postService.getById).toHaveBeenCalledWith('42');
    expect(component.post()).toEqual(post);
  });

  it('renders the post details', () => {
    const element = harness.routeNativeElement as HTMLElement;
    const title = element.querySelector('[data-testid="post-title"]') as HTMLElement;
    const author = element.querySelector('[data-testid="post-author"]') as HTMLElement;
    const topic = element.querySelector('[data-testid="post-topic"]') as HTMLElement;
    const content = element.querySelector('[data-testid="post-content"]') as HTMLElement;
    const date = element.querySelector('[data-testid="post-date"]') as HTMLElement;

    expect(title.textContent).toContain(post.title);
    expect(author.textContent).toContain(post.author_name);
    expect(topic.textContent).toContain(post.topic_title);
    expect(content.textContent).toContain(post.content);
    expect(date.textContent).toContain('07/06/24');
  });

  it('renders the back button to the posts list', () => {
    const element = harness.routeNativeElement as HTMLElement;
    const backButtonElement = element.querySelector(
      '[data-testid="back-button"]',
    ) as HTMLElement;
    const backButton = harness.routeDebugElement?.query(By.directive(MddBackButton))
      .componentInstance as MddBackButton;

    expect(backButtonElement).not.toBeNull();
    expect(backButton.route()).toBe('/posts');
  });

  it('renders the comment list with the route post id', () => {
    const element = harness.routeNativeElement as HTMLElement;
    const commentListElement = element.querySelector(
      '[data-testid="comment-list"]',
    ) as HTMLElement;
    const commentList = harness.routeDebugElement?.query(By.directive(CommentListStub))
      .componentInstance as CommentListStub;

    expect(commentListElement).not.toBeNull();
    expect(commentList.postId()).toBe('42');
  });
});
