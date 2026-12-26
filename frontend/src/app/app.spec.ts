import { Subject } from 'rxjs';
import { TestBed } from '@angular/core/testing';
import { App } from './app';
import { WealthService } from './wealth.service';

describe('App', () => {
  function create(subject: Subject<any>): { fixture: any; component: App } {
    TestBed.configureTestingModule({
      imports: [App],
      providers: [{ provide: WealthService, useValue: { getWealth: () => subject } }]
    });
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    return { fixture, component: fixture.componentInstance };
  }

  afterEach(() => TestBed.resetTestingModule());

  it('maps the API response and renders German date and EUR amount presentation', () => {
    const subject = new Subject<any[]>();
    const { fixture, component } = create(subject);
    subject.next([{ date: '2023-08-01', amount: '5269.00', currency: 'EUR' }]);
    fixture.detectChanges();

    expect(component.entries).toEqual([{ date: '2023-08-01', amount: '5269.00', currency: 'EUR' }]);
    expect(component.formatDate('2023-08-01')).toMatch(/1\.8\.2023/);
    expect(component.formatAmount('5269')).toContain('5.269');
    expect(fixture.nativeElement.textContent).toContain('5.269');
  });

  it('sorts API entries before generating chronological chart points', () => {
    const subject = new Subject<any[]>();
    const { fixture, component } = create(subject);
    subject.next([
      { date: '2023-08-06', amount: '5521.00', currency: 'EUR' },
      { date: '2023-08-01', amount: '5269.00', currency: 'EUR' }
    ]);
    fixture.detectChanges();

    expect(component.entries.map(entry => entry.date)).toEqual(['2023-08-01', '2023-08-06']);
    expect(component.chartPoints.split(' ').length).toBe(2);
    expect(component.trendPoints.split(' ').length).toBe(2);
  });

  it('shows the loading state until a response arrives', () => {
    const subject = new Subject<any[]>();
    const { fixture } = create(subject);
    expect(fixture.nativeElement.textContent).toContain('Loading wealth data...');
  });

  it('shows the empty state', () => {
    const subject = new Subject<any[]>();
    const { fixture } = create(subject);
    subject.next([]);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('No wealth data is available.');
  });

  it('shows the error state', () => {
    const subject = new Subject<any[]>();
    const { fixture } = create(subject);
    subject.error(new Error('unavailable'));
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Wealth data is currently unavailable.');
  });
});
