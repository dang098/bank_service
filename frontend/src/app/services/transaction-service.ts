import { inject, Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { map, Observable } from 'rxjs';
import { ApiResponse, PageResponse } from '../models/api-model';
import { TransactionResponse } from '../models/transaction-model';
import { API_URL } from './auth-service';

export interface DepositWithdrawRequest {
  accNum: string;
  amount: number;
  description?: string;
}
export interface TransferRequest {
  fromAccNum: string;
  toAccNum: string;
  amount: number;
  description?: string;
}
@Injectable({ providedIn: 'root' })
export class TransactionService {
  private readonly http = inject(HttpClient);

  getHistory(accNum: string, page = 0, size = 10): Observable<PageResponse<TransactionResponse>> {
    const params = new HttpParams().set('accNum', accNum).set('page', page).set('size', size);
    return this.http
      .get<ApiResponse<PageResponse<TransactionResponse>>>(`${API_URL}/transactions`, { params })
      .pipe(map((res) => this.unwrap(res)));
  }

  withdraw(req: DepositWithdrawRequest): Observable<TransactionResponse> {
    return this.http
      .post<ApiResponse<TransactionResponse>>(`${API_URL}/transactions/withdraw`, req)
      .pipe(map((res) => this.unwrap(res)));
  }

  transfer(req: TransferRequest): Observable<TransactionResponse> {
    return this.http
      .post<ApiResponse<TransactionResponse>>(`${API_URL}/transactions/transfer`, req)
      .pipe(map((res) => this.unwrap(res)));
  }

  deposit(req: DepositWithdrawRequest): Observable<TransactionResponse> {
    return this.http
      .post<ApiResponse<TransactionResponse>>(`${API_URL}/transactions/deposit`, req)
      .pipe(map((res) => this.unwrap(res)));
  }

  private unwrap<T>(res: ApiResponse<T>) {
    if (!res.result) {
      throw new Error(res.message ?? 'Không nhận được dữ liệu từ server');
    }
    return res.result;
  }
}
