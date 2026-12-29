import { Component, inject, OnInit, signal } from '@angular/core';
import { AccountService } from '../../services/account-service';
import { TransactionService } from '../../services/transaction-service';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { AccountResponse, AccountStatus } from '../../models/account-model';
import { finalize } from 'rxjs';
import { HttpErrorResponse } from '@angular/common/http';
import { ApiResponse } from '../../models/api-model';
import { MatPaginator, PageEvent } from '@angular/material/paginator';
import { MatError, MatFormField, MatInput, MatLabel } from '@angular/material/input';
import { MatOption, MatSelect } from '@angular/material/select';
import { MatButton } from '@angular/material/button';
import { MatCard } from '@angular/material/card';
import { VndPipe } from '../../pipes/vnd-pipe';
import { DatePipe } from '@angular/common';

@Component({
  imports: [
    FormsModule,
    MatFormField,
    MatLabel,
    MatInput,
    MatSelect,
    MatOption,
    MatButton,
    MatCard,
    ReactiveFormsModule,
    MatError,
    MatPaginator,
    VndPipe,
    DatePipe,
  ],
  selector: 'app-admin-account',
  styleUrl: './admin-account.css',
  templateUrl: './admin-account.html',
})
export class AdminAccount implements OnInit {
  private readonly accountService = inject(AccountService);
  private readonly transactionService = inject(TransactionService);
  private readonly fb = inject(FormBuilder);

  accounts = signal<AccountResponse[]>([]);
  isLoading = signal(false);
  errMessage = signal('');

  keyword = signal('');
  statusFilter = signal<AccountStatus | ''>('');
  pageIndex = signal(0);
  pageSize = signal(10);
  totalElement = signal(0);

  showCreat = signal(false);
  depositTarget = signal<AccountResponse | null>(null);
  isSubmitting = signal(false);
  actionErr = signal('');

  creatForm = this.fb.group({
    accNum: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(15)]],
    customerId: ['', Validators.required],
  });
  depositForm = this.fb.group({
    amount: [null as number | null, [Validators.required, Validators.min(1)]],
    description: [''],
  });

  ngOnInit(): void {
    this.loadAccount();
  }

  loadAccount(): void {
    this.isLoading.set(true);
    this.errMessage.set('');
    this.accountService
      .searchAccount(this.keyword(), this.statusFilter(), this.pageIndex(), this.pageSize())
      .pipe(finalize(() => this.isLoading.set(false)))
      .subscribe({
        next: (page) => {
          this.accounts.set(page.data);
          this.totalElement.set(page.totalElement);
        },
        error: (err) => {
          this.errMessage.set(this.getErrMessage(err));
        },
      });
  }

  onSearch(): void {
    this.pageIndex.set(0);
    this.loadAccount();
  }

  onStatusFilterChange(status: AccountStatus | ''): void {
    this.statusFilter.set(status);
    this.pageIndex.set(0);
    this.loadAccount();
  }

  onPageChange(event: PageEvent): void {
    this.pageIndex.set(event.pageIndex);
    this.pageSize.set(event.pageSize);
    this.loadAccount();
  }

  toggleCreate(): void {
    this.actionErr.set('');
    this.depositTarget.set(null);
    this.showCreat.update((v) => !v);
    if (this.showCreat()) {
      this.creatForm.reset();
    }
  }

  submitCreat(): void {
    if (this.creatForm.invalid) return;
    const data = this.creatForm.getRawValue();
    const accNum = data.accNum;
    const customerId = data.customerId;
    if (!accNum || !customerId) return;
    this.isSubmitting.set(true);
    this.actionErr.set('');
    this.accountService
      .createAccount({ accNum: accNum.trim(), customerId: customerId.trim() })
      .pipe(finalize(() => this.isSubmitting.set(false)))
      .subscribe({
        next: () => {
          this.showCreat.set(false);
          this.creatForm.reset();
          this.pageIndex.set(0);
          this.loadAccount();
        },
        error: (err) => {
          this.actionErr.set(this.getErrMessage(err));
        },
      });
  }

  changeStatus(acc: AccountResponse, status: AccountStatus): void {
    if (this.isSubmitting() || acc.status === status) return;
    this.isSubmitting.set(true);
    this.actionErr.set('');
    this.accountService
      .updateStatus(acc.id, status)
      .pipe(finalize(() => this.isSubmitting.set(false)))
      .subscribe({
        next: () => this.loadAccount(),
        error: (err) => this.actionErr.set(this.getErrMessage(err)),
      });
  }

  openDeposit(acc: AccountResponse): void {
    this.actionErr.set('');
    this.showCreat.set(false);
    this.depositTarget.set(acc);
    this.depositForm.reset({ amount: null, description: '' });
  }
  closeDeposit(): void {
    this.depositTarget.set(null);
    this.actionErr.set('');
  }

  submitDeposit(): void {
    const target = this.depositTarget();
    if (!target || this.depositForm.invalid) return;
    const data = this.depositForm.getRawValue();
    const amount = data.amount;
    const description = data.description;
    if (amount === null) return;
    this.isSubmitting.set(true);
    this.actionErr.set('');
    this.transactionService
      .deposit({
        accNum: target.accNum,
        amount: amount,
        description: description?.trim() || undefined,
      })
      .pipe(finalize(() => this.isSubmitting.set(false)))
      .subscribe({
        next: () => {
          this.depositTarget.set(null);
          this.depositForm.reset();
          this.loadAccount();
        },
        error: (err) => this.actionErr.set(this.getErrMessage(err)),
      });
  }

  private getErrMessage(err: unknown): string {
    if (err instanceof HttpErrorResponse) {
      const apiErr = err.error as ApiResponse<unknown> | null;
      return apiErr?.message ?? 'Không kết nối được server';
    }
    return err instanceof Error ? err.message : 'Có lỗi xảy ra';
  }
}
