import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Beneficio, BeneficioRequest, TransferRequest } from '../models/beneficio';

@Injectable({ providedIn: 'root' })
export class BeneficioService {
  private readonly url = 'http://localhost:8080/api/v1/beneficios';

  constructor(private http: HttpClient) {}

  findAll(): Observable<Beneficio[]> {
    return this.http.get<Beneficio[]>(this.url);
  }

  findById(id: number): Observable<Beneficio> {
    return this.http.get<Beneficio>(`${this.url}/${id}`);
  }

  create(req: BeneficioRequest): Observable<Beneficio> {
    return this.http.post<Beneficio>(this.url, req);
  }

  update(id: number, req: BeneficioRequest): Observable<Beneficio> {
    return this.http.put<Beneficio>(`${this.url}/${id}`, req);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }

  transfer(req: TransferRequest): Observable<{ message: string }> {
    return this.http.post<{ message: string }>(`${this.url}/transfer`, req);
  }
}
