import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  imports: [RouterLink],
  selector: 'mdd-back-button',
  styleUrl: './mdd-back-button.scss',
  templateUrl: './mdd-back-button.html',
})
export class MddBackButton {
  readonly route = input<string | string[]>('/');
  readonly ariaLabel = input('Retour à la page précédente');
}
