import { ComponentFixture, TestBed } from '@angular/core/testing';
import { List } from './list';
import { provideRouter } from '@angular/router';
import { Post } from '@feature/post/services/post';
import { of } from 'rxjs';

describe('List', () => {
  let component: List;
  let fixture: ComponentFixture<List>;

  const postService = {
    all: vi.fn(() => of([])),
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [List],
      providers: [provideRouter([]), { provide: Post, useValue: postService }],
    }).compileComponents();

    fixture = TestBed.createComponent(List);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
