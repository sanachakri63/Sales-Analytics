import { Component, inject, signal } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { filter } from 'rxjs';

interface NavItem {
  path: string;
  label: string;
  icon: string;
  description: string;
}

/** The app "shell": sidebar + top bar. The current page renders in <router-outlet>. */
@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './app.html',
})
export class App {
  private router = inject(Router);

  readonly nav: NavItem[] = [
    { path: '/dashboard', label: 'Overview', icon: 'bi-speedometer2', description: 'Company-wide KPIs and trends' },
    { path: '/orders', label: 'Orders', icon: 'bi-receipt', description: 'Search, filter, sort and page through every order line' },
    { path: '/products', label: 'Products', icon: 'bi-box-seam', description: 'Best sellers, profit leaders and loss makers' },
    { path: '/customers', label: 'Customers', icon: 'bi-people', description: 'Top customers and segment performance' },
    { path: '/regions', label: 'Regions', icon: 'bi-geo-alt', description: 'Revenue by region, state and city' },
    { path: '/sales', label: 'Sales', icon: 'bi-graph-up-arrow', description: 'Daily, monthly, quarterly and yearly sales' },
  ];

  sidebarOpen = signal(false);
  current = signal<NavItem>(this.nav[0]);

  constructor() {
    this.router.events.pipe(filter((e) => e instanceof NavigationEnd)).subscribe((e) => {
      const url = (e as NavigationEnd).urlAfterRedirects;
      this.current.set(this.nav.find((n) => url.startsWith(n.path)) ?? this.nav[0]);
      this.sidebarOpen.set(false);
    });
  }
}
