import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { IPost } from '@core/models/post.interface';
import { Post } from '@feature/post/services/post';
import { of } from 'rxjs';
import { PostList } from './post-list';

describe('PostList', () => {
  let component: PostList;
  let fixture: ComponentFixture<PostList>;

  const posts: IPost[] = [
    {
      id: 1,
      title: 'Oldest post',
      content: 'Oldest content',
      author_name: 'Author 1',
      topic_title: 'Frontend',
      created_at: new Date(2024, 0, 1),
    },
    {
      id: 2,
      title: 'Newest post',
      content: 'Newest content',
      author_name: 'Author 2',
      topic_title: 'Backend',
      created_at: new Date(2024, 0, 3),
    },
    {
      id: 3,
      title: 'Middle post',
      content: 'Middle content',
      author_name: 'Author 3',
      topic_title: 'Frontend',
      created_at: new Date(2024, 0, 2),
    },
  ];
  const postService = {
    feed: vi.fn(() => of(posts)),
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PostList],
      providers: [provideRouter([]), { provide: Post, useValue: postService }],
    }).compileComponents();

    fixture = TestBed.createComponent(PostList);
    component = fixture.componentInstance;
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('loads posts and sorts them from newest to the oldest', () => {
    expect(postService.feed).toHaveBeenCalledOnce();
    expect(component.orderedPosts().map((post) => post.id)).toEqual([2, 3, 1]);
  });

  it('toggles the order and updates the arrow direction', () => {
    const orderControl = fixture.nativeElement.querySelector('.order-by') as HTMLElement;

    expect(fixture.nativeElement.querySelector('mat-icon').textContent).toContain(
      'keyboard_arrow_down',
    );

    orderControl.click();
    fixture.detectChanges();

    expect(component.orderedPosts().map((post) => post.id)).toEqual([1, 3, 2]);
    expect(fixture.nativeElement.querySelector('mat-icon').textContent).toContain(
      'keyboard_arrow_up',
    );
  });
});
