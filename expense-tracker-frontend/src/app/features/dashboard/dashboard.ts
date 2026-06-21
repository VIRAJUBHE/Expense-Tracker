import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule],
  template: `
    <section class="page-header">
      <p class="eyebrow">Dashboard</p>
      <h1>Expense Tracker & Budget Planner</h1>
      <p>Summary cards and analytics charts will be connected in upcoming feature branches.</p>
    </section>

    <section class="placeholder-grid">
      <article><strong>Total income</strong><span>Ready for analytics</span></article>
      <article><strong>Total expenses</strong><span>Ready for analytics</span></article>
      <article><strong>Budget health</strong><span>Ready for budgets</span></article>
    </section>
  `,
  styles: [`
    .page-header { margin-bottom: 24px; }
    .eyebrow { margin: 0; color: #0f766e; font-weight: 900; text-transform: uppercase; }
    h1 { margin: 4px 0 8px; }
    p { color: #5a6862; }
    .placeholder-grid { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 16px; }
    article { border: 1px solid #dbe4df; border-radius: 8px; padding: 20px; background: #fff; }
    strong, span { display: block; }
    span { margin-top: 8px; color: #687771; }
    @media (max-width: 760px) { .placeholder-grid { grid-template-columns: 1fr; } }
  `],
})
export class DashboardComponent {
}
