import { Component, signal } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { form, required } from '@angular/forms/signals';
import { MddInput } from './mdd-input';

@Component({
  imports: [MddInput],
  template: `
    <mdd-input id="email" label="Email" type="email" [field]="testForm.email" />
    <mdd-input
      id="search"
      placeholder="Search"
      [field]="testForm.search"
    />
  `,
})
class TestHost {
  readonly model = signal({ email: '', search: '' });
  readonly testForm = form(this.model, (schemaPath) => {
    required(schemaPath.email, { message: 'Email is required' });
    required(schemaPath.search, { message: 'Search is required' });
  });
}

describe('MddInput', () => {
  let fixture: ComponentFixture<TestHost>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TestHost],
      providers: [],
    }).compileComponents();

    fixture = TestBed.createComponent(TestHost);
    fixture.detectChanges();
  });

  it('renders the label and input with their configured attributes', () => {
    const label = fixture.nativeElement.querySelector('label') as HTMLLabelElement;
    const input = fixture.nativeElement.querySelector('input') as HTMLInputElement;

    expect(label.textContent).toContain('Email');
    expect(label.htmlFor).toBe('email');
    expect(input.id).toBe('email');
    expect(input.type).toBe('email');
  });

  it('renders an input with a placeholder without a label', () => {
    const input = fixture.nativeElement.querySelector('input#search') as HTMLInputElement;
    const label = fixture.nativeElement.querySelector('label[for="search"]');

    expect(input.placeholder).toBe('Search');
    expect(label).toBeNull();
  });

  it('updates the field value when the user types', () => {
    const input = fixture.nativeElement.querySelector('input') as HTMLInputElement;

    input.value = 'user@example.com';
    input.dispatchEvent(new Event('input'));
    fixture.detectChanges();

    expect(fixture.componentInstance.model().email).toBe('user@example.com');
  });

  it('displays the validation error after the field is touched', () => {
    const input = fixture.nativeElement.querySelector('input') as HTMLInputElement;

    input.dispatchEvent(new Event('blur'));
    fixture.detectChanges();

    const error = fixture.nativeElement.querySelector('.error-list li') as HTMLElement;

    expect(error.textContent).toContain('Email is required');
    expect(input.getAttribute('aria-invalid')).toBe('true');
    expect(input.getAttribute('aria-describedby')).toBe('email-errors');
  });

  it('does not display errors before the field is touched', () => {
    expect(fixture.nativeElement.querySelector('.error-list')).toBeNull();
    expect(fixture.nativeElement.querySelector('input').getAttribute('aria-invalid')).toBe('false');
  });
});
