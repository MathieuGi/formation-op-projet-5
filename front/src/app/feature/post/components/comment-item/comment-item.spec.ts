import { ComponentFixture, TestBed } from '@angular/core/testing';
import { IComment } from '@core/models/comment.interface';
import { CommentItem } from './comment-item';

describe('CommentItem', () => {
  let fixture: ComponentFixture<CommentItem>;

  const comment: IComment = {
    username: 'test-user',
    content: 'Comment content',
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CommentItem],
    }).compileComponents();

    fixture = TestBed.createComponent(CommentItem);
    fixture.componentRef.setInput('comment', comment);
    fixture.detectChanges();
  });

  it('renders the username and comment content', () => {
    const username = fixture.nativeElement.querySelector('.username') as HTMLElement;
    const content = fixture.nativeElement.querySelector('.content') as HTMLElement;

    expect(username.textContent).toContain(comment.username);
    expect(content.textContent).toContain(comment.content);
  });
});
