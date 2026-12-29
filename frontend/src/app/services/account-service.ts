import { inject, Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { map, Observable } from 'rxjs';
import { AccountResponse, AccountStatus } from '../models/account-model';
import { ApiResponse, PageResponse } from '../models/api-model';
import { API_URL } from './auth-service';

export interface AccountCreationRequest {
  accNum: string;
  customerId: string;
}

@Injectable({ providedIn: 'root' })
export class AccountService {
  private readonly http = inject(HttpClient);

  getMyAccounts(): Observable<AccountResponse[]> {
    return this.http
      .get<ApiResponse<AccountResponse[]>>(`${API_URL}/accounts/myAccount`)
      .pipe(map((res) => res.result ?? []));
  }

  searchAccount(
    keyword: string,
    status: AccountStatus | '',
    page = 0,
    size = 10,
  ): Observable<PageResponse<AccountResponse>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (keyword.trim()) {
      params = params.set('keyword', keyword.trim());
    }
    if (status) {
      params = params.set('status', status);
    }
    return this.http
      .get<ApiResponse<PageResponse<AccountResponse>>>(`${API_URL}/accounts`, { params })
      .pipe(map((res) => this.unwrap(res)));
  }

  createAccount(req: AccountCreationRequest): Observable<AccountResponse> {
    return this.http
      .post<ApiResponse<AccountResponse>>(`${API_URL}/accounts`, req)
      .pipe(map((res) => this.unwrap(res)));
  }

  updateStatus(id: string, status: AccountStatus): Observable<AccountResponse> {
    return this.http
      .patch<ApiResponse<AccountResponse>>(`${API_URL}/accounts/${id}`, { status })
      .pipe(map((res) => this.unwrap(res)));
  }

  private unwrap<T>(res: ApiResponse<T>): T {
    if (!res.result) {
      throw new Error(res.message ?? 'Không nhận được dữ liệu từ server');
    }
    return res.result;
  }
}
