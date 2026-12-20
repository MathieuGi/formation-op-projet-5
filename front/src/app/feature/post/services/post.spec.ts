import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { IPost } from '@core/models/post.interface';
import { PostRequest } from '@core/models/requests/post-request.interface';
import { Post } from './post';

describe('Post', () => {
  let service: Post;
  let http: HttpTestingController;

  const post: IPost = {
    id: 1,
    title: 'Post title',
    content: 'Post content',
    author_name: 'test-user',
    topic_title: 'Frontend',
    created_at: new Date(2024, 5, 7),
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });

    service = TestBed.inject(Post);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('loads all posts', () => {
    let result: IPost[] | undefined;

    service.all().subscribe((response) => (result = response));

    const request = http.expectOne({ method: 'GET', url: '/api/posts' });
    request.flush([post]);

    expect(result).toEqual([post]);
  });

  it('loads feed posts', () => {
    let result: IPost[] | undefined;

    service.feed().subscribe((response) => (result = response));

    const request = http.expectOne({ method: 'GET', url: '/api/posts/feed' });
    request.flush([post]);

    expect(result).toEqual([post]);
  });

  it('loads a post by id', () => {
    let result: IPost | undefined;

    service.getById('1').subscribe((response) => (result = response));

    const request = http.expectOne({ method: 'GET', url: '/api/posts/1' });
    request.flush(post);

    expect(result).toEqual(post);
  });

  it('creates a post', () => {
    const postRequest: PostRequest = {
      title: 'Post title',
      content: 'Post content',
      topic_id: 1,
    };
    let result: { message: string } | undefined;

    service.create(postRequest).subscribe((response) => (result = response));

    const request = http.expectOne({ method: 'POST', url: '/api/posts' });
    expect(request.request.body).toEqual(postRequest);
    request.flush({ message: 'Post created' });

    expect(result).toEqual({ message: 'Post created' });
  });
});
