import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Component } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { SubscribedList } from '@feature/topic/components/subscribed-list/subscribed-list';
import { UserForm } from '@feature/user/components/user-form/user-form';
import { Profile } from './profile';

@Component({
  selector: 'mdd-user-form',
  template: '',
})
class FormStub {}

@Component({
  selector: 'mdd-subscribed-list',
  template: '',
})
class SubscribedListStub {}

describe('Profile', () => {
  let component: Profile;
  let fixture: ComponentFixture<Profile>;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      imports: [Profile, FormStub, SubscribedListStub],
    }).overrideComponent(Profile, {
      remove: { imports: [UserForm, SubscribedList] },
      add: { imports: [FormStub, SubscribedListStub] },
    });
    await TestBed.compileComponents();

    fixture = TestBed.createComponent(Profile);
    component = fixture.componentInstance;
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('renders the divider after the user form', () => {
    expect(fixture.nativeElement.querySelector('mdd-user-form + mat-divider')).not.toBeNull();
  });

  it('renders the form, divider and subscribed list in order', () => {
    const container = fixture.nativeElement.querySelector('.container');

    expect(container.children).toHaveLength(3);
    expect(container.children[0].tagName).toBe('MDD-FORM');
    expect(container.children[1].tagName).toBe('MAT-DIVIDER');
    expect(container.children[2].tagName).toBe('MDD-SUBSCRIBED-LIST');
  });
});

describe('Profile integration', () => {
  let fixture: ComponentFixture<Profile>;
  let http: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Profile],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(Profile);
    loadProfile();
  });

  afterEach(() => {
    http.verify();
    localStorage.removeItem('token');
  });

  function loadProfile(): void {
    fixture.detectChanges();

    const userRequest = http.expectOne({ method: 'GET', url: '/api/user' });
    userRequest.flush({ username: 'test-user', email: 'test@example.com' });

    const topicsRequest = http.expectOne({ method: 'GET', url: '/api/topics/subscribed' });
    topicsRequest.flush([
      {
        id: 1,
        title: 'Frontend',
        description: 'Frontend development',
        subscribed: true,
      },
    ]);
    fixture.detectChanges();
  }

  it('loads the user profile and subscribed topics', () => {
    const inputs = fixture.nativeElement.querySelectorAll('input') as NodeListOf<HTMLInputElement>;

    expect(inputs[0].value).toBe('test-user');
    expect(inputs[1].value).toBe('test@example.com');
    expect(fixture.nativeElement.textContent).toContain('Frontend');
  });

  it('updates the user profile', async () => {
    const usernameInput = fixture.nativeElement.querySelector(
      'input#username',
    ) as HTMLInputElement;
    usernameInput.value = 'updated-user';
    usernameInput.dispatchEvent(new Event('input', { bubbles: true }));
    await fixture.whenStable();
    fixture.detectChanges();

    const submitButton = fixture.nativeElement.querySelector(
      'button[type="submit"]',
    ) as HTMLButtonElement;
    submitButton.click();

    const updateRequest = http.expectOne({ method: 'PUT', url: '/api/user' });
    expect(updateRequest.request.body).toEqual({
      username: 'updated-user',
      email: 'test@example.com',
      password: '',
    });
    updateRequest.flush({ token: 'test-token' });
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('.success-message').textContent).toContain(
      'Profil mis à jour avec succès.',
    );
  });

  it('unsubscribes from a topic', () => {
    const unsubscribeButton = fixture.nativeElement.querySelector(
      '[data-testid="btn-unsub"]',
    ) as HTMLButtonElement;
    unsubscribeButton.click();

    const unsubscribeRequest = http.expectOne({
      method: 'DELETE',
      url: '/api/topics/1/subscribe',
    });
    unsubscribeRequest.flush({ message: 'Topic unsubscribed' });

    const reloadRequest = http.expectOne({ method: 'GET', url: '/api/topics/subscribed' });
    reloadRequest.flush([]);
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[data-testid="topic-item-1"]')).toBeNull();
  });
});
