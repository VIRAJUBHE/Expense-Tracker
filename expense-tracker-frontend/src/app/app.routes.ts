import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { AppLayoutComponent } from './core/layout/app-layout/app-layout';

export const routes: Routes = [
  { path: 'login', loadComponent: () => import('./features/auth/login/login').then((m) => m.LoginComponent) },
  { path: 'register', loadComponent: () => import('./features/auth/register/register').then((m) => m.RegisterComponent) },
  {
    path: '',
    component: AppLayoutComponent,
    canActivate: [authGuard],
    children: [
      { path: 'dashboard', loadComponent: () => import('./features/dashboard/dashboard').then((m) => m.DashboardComponent) },
      { path: 'categories', loadComponent: () => import('./features/categories/categories').then((m) => m.CategoriesComponent) },
      { path: 'transactions', loadComponent: () => import('./features/transactions/transactions').then((m) => m.TransactionsComponent) },
      { path: 'budgets', loadComponent: () => import('./features/budgets/budgets').then((m) => m.BudgetsComponent) },
      { path: 'recurring', loadComponent: () => import('./features/recurring/recurring').then((m) => m.RecurringTransactionsComponent) },
      { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
    ],
  },
  { path: '**', redirectTo: 'dashboard' },
];



