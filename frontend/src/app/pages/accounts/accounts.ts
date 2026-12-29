import { Component, inject, OnInit, signal } from '@angular/core';
import { AccountResponse } from '../../models/account-model';
import { AccountCard } from '../../components/account-card/account-card';
import { AccountService } from '../../services/account-service';
import { finalize } from 'rxjs';
import { HttpErrorResponse } from '@angular/common/http';
import { ApiResponse } from '../../models/api-model';

@Component({
  imports: [AccountCard],
  selector: 'app-accounts',
  styleUrl: './accounts.css',
  templateUrl: './accounts.html',
})
export class Accounts implements OnInit {
  private readonly accountService = inject(AccountService);
  protected readonly accounts = signal<AccountResponse[]>([]);
  protected readonly isLoading = signal(false);
  protected readonly errMessage = signal('');
  ngOnInit() {
    this.loadAccounts();
  }

  private loadAccounts() {
    this.isLoading.set(true);
    this.errMessage.set('');
    this.accountService
      .getMyAccounts()
      .pipe(finalize(() => this.isLoading.set(false)))
      .subscribe({
        next: (data) => this.accounts.set(data),
        error: (err: unknown) => {
          if (err instanceof HttpErrorResponse) {
            const apiErr = err.error as ApiResponse<unknown> | undefined;
            this.errMessage.set(apiErr?.message ?? 'Không tải được danh sách tài khoản');
            return;
          }
          this.errMessage.set('Đã có lỗi xảy ra');
        },
      });
  }
}
