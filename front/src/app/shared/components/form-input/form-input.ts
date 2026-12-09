import { Component, computed, input } from '@angular/core';
import { FormField } from '@angular/forms/signals';
import type { FieldTree } from '@angular/forms/signals';

@Component({
  imports: [FormField],
  selector: 'app-form-input',
  styleUrl: './form-input.scss',
  templateUrl: './form-input.html',
})
export class FormInput {
  readonly field = input.required<FieldTree<string>>();
  readonly fieldState = computed(() => this.field()());
  readonly id = input.required<string>();
  readonly label = input.required<string>();
  readonly type = input<'text' | 'email' | 'password'>('text');
}
