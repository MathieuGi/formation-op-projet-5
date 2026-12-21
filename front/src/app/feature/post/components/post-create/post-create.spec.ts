import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { provideRouter, Router } from '@angular/router';
import { ITopic } from '@core/models/topic.interface';
import { Topic } from '@core/services/topic';
import { Post } from '@feature/post/services/post';
import { MddBackButton } from '@shared/components/mdd-back-button/mdd-back-button';
import { of, throwError } from 'rxjs';
import { PostCreate } from './post-create';

describe('PostCreate', () => {
  let component: PostCreate;
  let fixture: ComponentFixture<PostCreate>;
  let router: Router;

  const topics: ITopic[] = [
    { id: 1, title: 'Frontend', description: 'Frontend development', subscribed: false },
    { id: 2, title: 'Backend', description: 'Backend development', subscribed: false },
  ];
  const topicService = {
    all: vi.fn(() => of(topics)),
  };
  const postService = {
    create: vi.fn(() => of({ message: 'Post created' })),
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PostCreate],
      providers: [
        provideRouter([]),
        { provide: Topic, useValue: topicService },
        { provide: Post, useValue: postService },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(PostCreate);
    component = fixture.componentInstance;
    router = TestBed.inject(Router);
    vi.spyOn(router, 'navigate').mockResolvedValue(true);
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('renders a back button to the posts list', () => {
    const backButtonElement = fixture.nativeElement.querySelector(
      '[data-testid="back-button"]',
    ) as HTMLElement;
    const backButton = fixture.debugElement.query(By.directive(MddBackButton))
      .componentInstance as MddBackButton;

    expect(backButtonElement).not.toBeNull();
    expect(backButtonElement.parentElement?.classList.contains('container')).toBe(true);
    expect(backButtonElement.nextElementSibling?.tagName).toBe('MAIN');
    expect(backButton.route()).toBe('/posts');
  });

  it('loads topics and displays them in the select', () => {
    const options = fixture.nativeElement.querySelectorAll(
      'select option',
    ) as NodeListOf<HTMLOptionElement>;

    expect(topicService.all).toHaveBeenCalledOnce();
    expect(options).toHaveLength(3);
    expect(options[1].textContent).toContain('Frontend');
    expect(options[2].textContent).toContain('Backend');
  });

  it('enables creation only when the form is valid', async () => {
    const titleInput = fixture.nativeElement.querySelector('#title') as HTMLInputElement;
    const contentTextarea = fixture.nativeElement.querySelector(
      '#content',
    ) as HTMLTextAreaElement;
    const topicSelect = fixture.nativeElement.querySelector('#topic') as HTMLSelectElement;
    const submitButton = fixture.nativeElement.querySelector(
      'button[type="submit"]',
    ) as HTMLButtonElement;

    expect(submitButton.disabled).toBe(true);

    titleInput.value = 'Post title';
    titleInput.dispatchEvent(new Event('input', { bubbles: true }));
    contentTextarea.value = 'Post content';
    contentTextarea.dispatchEvent(new Event('input', { bubbles: true }));
    topicSelect.value = '1';
    topicSelect.dispatchEvent(new Event('input', { bubbles: true }));
    await fixture.whenStable();
    fixture.detectChanges();

    expect(submitButton.disabled).toBe(false);
  });

  it('creates a post with the selected topic', async () => {
    const titleInput = fixture.nativeElement.querySelector('#title') as HTMLInputElement;
    const contentTextarea = fixture.nativeElement.querySelector(
      '#content',
    ) as HTMLTextAreaElement;
    const topicSelect = fixture.nativeElement.querySelector('#topic') as HTMLSelectElement;

    titleInput.value = '  Post title  ';
    titleInput.dispatchEvent(new Event('input', { bubbles: true }));
    contentTextarea.value = '  Post content  ';
    contentTextarea.dispatchEvent(new Event('input', { bubbles: true }));
    topicSelect.value = '1';
    topicSelect.dispatchEvent(new Event('input', { bubbles: true }));
    await fixture.whenStable();
    fixture.detectChanges();

    const submitButton = fixture.nativeElement.querySelector(
      'button[type="submit"]',
    ) as HTMLButtonElement;
    submitButton.click();

    expect(postService.create).toHaveBeenCalledWith({
      title: 'Post title',
      content: 'Post content',
      topic_id: 1,
    });
    expect(router.navigate).toHaveBeenCalledWith(['/posts']);
  });

  it('displays an error when post creation fails', async () => {
    postService.create.mockReturnValueOnce(throwError(() => new Error('API error')));

    const titleInput = fixture.nativeElement.querySelector('#title') as HTMLInputElement;
    const contentTextarea = fixture.nativeElement.querySelector(
      '#content',
    ) as HTMLTextAreaElement;
    const topicSelect = fixture.nativeElement.querySelector('#topic') as HTMLSelectElement;

    titleInput.value = 'Post title';
    titleInput.dispatchEvent(new Event('input', { bubbles: true }));
    contentTextarea.value = 'Post content';
    contentTextarea.dispatchEvent(new Event('input', { bubbles: true }));
    topicSelect.value = '1';
    topicSelect.dispatchEvent(new Event('input', { bubbles: true }));
    await fixture.whenStable();
    fixture.detectChanges();

    const submitButton = fixture.nativeElement.querySelector(
      'button[type="submit"]',
    ) as HTMLButtonElement;
    submitButton.click();
    await fixture.whenStable();
    fixture.detectChanges();

    expect(component.error()).toBe("Impossible de créer l'article.");
    expect(fixture.nativeElement.querySelector('[role="alert"]').textContent).toContain(
      "Impossible de créer l'article.",
    );
  });
});
