import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { IComment } from '@core/models/comment.interface';
import { Comment } from './comment';

describe('Comment', () => {
  let service: Comment;
  let http: HttpTestingController;

  const comments: IComment[] = [
    { username: 'test-user', content: 'First comment' },
    { username: 'other-user', content: 'Second comment' },
  ];

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });

    service = TestBed.inject(Comment);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
  });

  it('loads comments for a post', () => {
    let result: IComment[] | undefined;

    service.all('1').subscribe((response) => (result = response));

    const request = http.expectOne({ method: 'GET', url: '/api/posts/1/comments' });
    request.flush(comments);

    expect(result).toEqual(comments);
  });

  it('creates a comment for a post', () => {
    const comment: IComment = { username: 'test-user', content: 'New comment' };
    let result: IComment | undefined;

    service.create('1', comment.content).subscribe((response) => (result = response));

    const request = http.expectOne({ method: 'POST', url: '/api/posts/1/comments' });
    expect(request.request.body).toEqual({ content: comment.content });
    request.flush(comment);

    expect(result).toEqual(comment);
  });
});
