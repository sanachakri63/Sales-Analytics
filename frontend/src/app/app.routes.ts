import { Routes } from '@angular/router';

/**
 * One URL per page. loadComponent = the page's code is downloaded only
 * when the user opens it (lazy loading), which keeps the first load fast.
 */
export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
  {
    path: 'dashboard',
    title: 'Overview · Sales Analytics',
    loadComponent: () => import('./pages/dashboard/dashboard.component').then((m) => m.DashboardComponent),
  },
  {
    path: 'orders',
    title: 'Orders · Sales Analytics',
    loadComponent: () => import('./pages/orders/orders.component').then((m) => m.OrdersComponent),
  },
  {
    path: 'products',
    title: 'Products · Sales Analytics',
    loadComponent: () => import('./pages/products/products.component').then((m) => m.ProductsComponent),
  },
  {
    path: 'customers',
    title: 'Customers · Sales Analytics',
    loadComponent: () => import('./pages/customers/customers.component').then((m) => m.CustomersComponent),
  },
  {
    path: 'regions',
    title: 'Regions · Sales Analytics',
    loadComponent: () =>
      import('./pages/regional-analytics/regional-analytics.component').then((m) => m.RegionalAnalyticsComponent),
  },
  {
    path: 'sales',
    title: 'Sales · Sales Analytics',
    loadComponent: () =>
      import('./pages/sales-analytics/sales-analytics.component').then((m) => m.SalesAnalyticsComponent),
  },
  { path: '**', redirectTo: 'dashboard' },
];
