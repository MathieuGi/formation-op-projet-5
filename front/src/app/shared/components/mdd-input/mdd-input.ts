import { Component, computed, input } from '@angular/core';
import { FormField } from '@angular/forms/signals';
import type { FieldTree } from '@angular/forms/signals';

@Component({
  imports: [FormField],
  selector: 'mdd-input',
  styleUrl: './mdd-input.scss',
  templateUrl: './mdd-input.html',
})
export class MddInput {
  readonly field = input.required<FieldTree<string>>();
  readonly fieldState = computed(() => this.field()());
  readonly id = input.required<string>();
  readonly label = input<string>();
  readonly placeholder = input<string>();
  readonly type = input<'text' | 'email' | 'password'>('text');
}
