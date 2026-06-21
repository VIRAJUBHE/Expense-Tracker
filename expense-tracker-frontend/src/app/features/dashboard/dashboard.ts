import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule],
  template: `
    <section class="page-shell">
      <p class="eyebrow">Dashboard</p>
      <h1>Expense Tracker & Budget Planner</h1>
      <p>Analytics and summary cards will appear here as feature branches are merged.</p>
      <button type="button" (click)="logout()">Logout</button>
    </section>
  `,
  styles: [`
    .page-shell { max-width: 960px; margin: 48px auto; padding: 24px; }
    .eyebrow { color: #0f766e; font-weight: 700; text-transform: uppercase; }
    button { margin-top: 16px; border: 0; background: #0f766e; color: white; padding: 10px 16px; border-radius: 8px; cursor: pointer; }
  `],
})
export class DashboardComponent {
  private readonly authService = inject(AuthService);

  logout(): void {
    this.authService.logout();
    window.location.assign('/login');
  }
}
