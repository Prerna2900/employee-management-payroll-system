import { Component, input } from '@angular/core';

@Component({
  selector: 'app-stat-card',
  standalone: true,
  templateUrl: './stat-card.component.html',
  styleUrl: './stat-card.component.scss'
})
export class StatCardComponent {
  readonly label = input.required<string>();
  readonly value = input.required<string>();
  readonly icon = input.required<string>();
  readonly tone = input<'purple' | 'blue' | 'green' | 'amber' | 'rose'>('purple');
  readonly hint = input<string>('');
  readonly hintIcon = input<string>('bi-arrow-up-right');
  readonly loading = input<boolean>(false);
}
