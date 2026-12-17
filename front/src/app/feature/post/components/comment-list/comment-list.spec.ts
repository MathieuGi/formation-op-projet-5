import { ComponentFixture, TestBed } from '@angular/core/testing';
import { IComment } from '@core/models/comment.interface';
import { Comment } from '@feature/post/services/comment';
import { of } from 'rxjs';
import { CommentList } from './comment-list';

describe('CommentList', () => {
  let fixture: ComponentFixture<CommentList>;

  const comments: IComment[] = [
    { username: 'test-user', content: 'First comment' },
    { username: 'other-user', content: 'Second comment' },
  ];
  const createdComment: IComment = {
    username: 'test-user',
    content: 'New comment',
  };
  const commentService = {
    all: vi.fn(() => of(comments)),
    create: vi.fn(() => of(createdComment)),
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CommentList],
      providers: [{ provide: Comment, useValue: commentService }],
    }).compileComponents();

    fixture = TestBed.createComponent(CommentList);
    fixture.componentRef.setInput('postId', '1');
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('loads and renders comments for the post', () => {
    expect(commentService.all).toHaveBeenCalledWith('1');
    expect(fixture.nativeElement.textContent).toContain('First comment');
    expect(fixture.nativeElement.textContent).toContain('Second comment');
  });

  it('creates a comment and appends it to the list', () => {
    const textarea = fixture.nativeElement.querySelector('textarea') as HTMLTextAreaElement;
    textarea.value = createdComment.content;
    textarea.dispatchEvent(new Event('input', { bubbles: true }));
    fixture.detectChanges();

    const submitButton = fixture.nativeElement.querySelector(
      'button[type="submit"]',
    ) as HTMLButtonElement;
    submitButton.click();
    fixture.detectChanges();

    expect(commentService.create).toHaveBeenCalledWith('1', createdComment.content);
    expect(fixture.nativeElement.textContent).toContain(createdComment.content);
    expect(textarea.value).toBe('');
  });

  it.each([3, 2501])(
    'rejects comment content with %i characters',
    (contentLength) => {
      const textarea = fixture.nativeElement.querySelector(
        'textarea',
      ) as HTMLTextAreaElement;
      textarea.value = 'x'.repeat(contentLength);
      textarea.dispatchEvent(new Event('input', { bubbles: true }));
      fixture.detectChanges();

      const submitButton = fixture.nativeElement.querySelector(
        'button[type="submit"]',
      ) as HTMLButtonElement;
      submitButton.click();
      fixture.detectChanges();

      expect(commentService.create).not.toHaveBeenCalled();
      expect(fixture.nativeElement.querySelector('.error-message').textContent).toContain(
        'Le commentaire doit contenir entre 4 et 2500 caractères.',
      );
    },
  );

  it.each([4, 2500])(
    'accepts comment content with %i characters',
    (contentLength) => {
      const content = 'x'.repeat(contentLength);
      const textarea = fixture.nativeElement.querySelector(
        'textarea',
      ) as HTMLTextAreaElement;
      textarea.value = content;
      textarea.dispatchEvent(new Event('input', { bubbles: true }));
      fixture.detectChanges();

      const submitButton = fixture.nativeElement.querySelector(
        'button[type="submit"]',
      ) as HTMLButtonElement;
      submitButton.click();
      fixture.detectChanges();

      expect(commentService.create).toHaveBeenCalledWith('1', content);
      expect(fixture.nativeElement.querySelector('.error-message')).toBeNull();
    },
  );
});
