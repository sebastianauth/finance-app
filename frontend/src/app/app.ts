import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { NgFor, NgIf } from '@angular/common';
import { WealthService } from './wealth.service';
import { WealthEntry } from './wealth.model';
import { linearTrend } from './trend';

@Component({
  selector: 'app-root',
  imports: [NgIf, NgFor],
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App implements OnInit {
  private readonly wealthService = inject(WealthService);
  private readonly changeDetector = inject(ChangeDetectorRef);

  entries: WealthEntry[] = [];
  loading = true;
  error = false;
  chartPoints = '';
  trendPoints = '';
  chartMinimum = 0;
  chartMaximum = 0;

  ngOnInit(): void {
    this.wealthService.getWealth().subscribe({
      next: entries => {
        this.entries = [...entries].sort((a, b) => a.date.localeCompare(b.date));
        this.buildChart();
        this.loading = false;
        this.changeDetector.markForCheck();
      },
      error: () => {
        this.error = true;
        this.loading = false;
        this.changeDetector.markForCheck();
      }
    });
  }

  formatDate(value: string): string {
    return new Intl.DateTimeFormat('de-DE').format(new Date(`${value}T00:00:00`));
  }

  formatAmount(value: string): string {
    return new Intl.NumberFormat('de-DE', {
      style: 'currency',
      currency: 'EUR'
    }).format(Number(value));
  }

  private buildChart(): void {
    if (this.entries.length === 0) return;
    const values = this.entries.map(entry => Number(entry.amount));
    const trend = linearTrend(values);
    const min = Math.min(...values, ...trend);
    const max = Math.max(...values, ...trend);
    const range = max - min || 1;
    this.chartMinimum = min;
    this.chartMaximum = max;

    const point = (index: number, value: number): string => {
      const x = 50 + index * (700 / Math.max(1, values.length - 1));
      const y = 270 - ((value - min) / range) * 230;
      return `${x},${y}`;
    };

    this.chartPoints = values.map((value, index) => point(index, value)).join(' ');
    this.trendPoints = trend.map((value, index) => point(index, value)).join(' ');
  }
}
