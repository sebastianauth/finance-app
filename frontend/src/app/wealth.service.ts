import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { WealthEntry } from './wealth.model';

@Injectable({ providedIn: 'root' })
export class WealthService {
  private readonly http = inject(HttpClient);

  getWealth(): Observable<WealthEntry[]> {
    return this.http.get<WealthEntry[]>('/api/wealth');
  }
}
