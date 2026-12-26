import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { WealthService } from './wealth.service';

describe('WealthService', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [WealthService, provideHttpClient(), provideHttpClientTesting()]
    });
  });

  it('loads wealth entries', () => {
    const service = TestBed.inject(WealthService);
    const http = TestBed.inject(HttpTestingController);
    const entries = [{ date: '2023-08-01', amount: '5269.00', currency: 'EUR' }];

    service.getWealth().subscribe(result => {
      expect(result).toEqual(entries);
      expect(result[0]).toEqual(expect.objectContaining({
        date: '2023-08-01',
        amount: '5269.00',
        currency: 'EUR'
      }));
    });
    const request = http.expectOne('/api/wealth');
    expect(request.request.method).toBe('GET');
    request.flush(entries);
  });

  afterEach(() => TestBed.inject(HttpTestingController).verify());
});
