import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { IPost } from '@core/models/post.interface';
import { PostItem } from './post-item';

describe('PostItem', () => {
  let component: PostItem;
  let fixture: ComponentFixture<PostItem>;
  const post: IPost = {
    id: 1,
    title: 'Post title',
    content: 'x'.repeat(250),
    author_name: 'Author',
    topic_title: 'Topic',
    created_at: new Date(2024, 5, 7),
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PostItem],
      providers: [provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(PostItem);
    component = fixture.componentInstance;
    fixture.componentRef.setInput('post', post);
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('formats the creation date as day/month/two-digit year', () => {
    const date = fixture.nativeElement.querySelector('.infos p') as HTMLParagraphElement;

    expect(date.textContent?.trim()).toBe('07/06/24');
  });

  it('truncates the content to 200 characters and appends an ellipsis', () => {
    const content = fixture.nativeElement.querySelector('.description') as HTMLElement;

    expect(content.textContent).toContain(post.content.slice(0, 200));
    expect(content.textContent).toContain('...');
  });

  it('does not append an ellipsis when the content is less than 200 characters', () => {
    const shortPost = { ...post, content: 'x'.repeat(199) };
    fixture.componentRef.setInput('post', shortPost);
    fixture.detectChanges();

    const content = fixture.nativeElement.querySelector('.description') as HTMLElement;

    expect(content.textContent).toContain(shortPost.content);
    expect(content.textContent).not.toContain('...');
  });
});
