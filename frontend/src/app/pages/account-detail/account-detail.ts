import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { MatButton } from '@angular/material/button';
import { MatCard } from '@angular/material/card';
import { VndPipe } from '../../pipes/vnd-pipe';
import { DatePipe } from '@angular/common';
import { TransactionItem } from '../../components/transaction-item/transaction-item';
import { AccountService } from '../../services/account-service';
import { TransactionService } from '../../services/transaction-service';
import { AccountResponse } from '../../models/account-model';
import { TransactionResponse } from '../../models/transaction-model';
import { finalize } from 'rxjs';
import { HttpErrorResponse } from '@angular/common/http';
import { ApiResponse } from '../../models/api-model';
import { MatPaginator, PageEvent } from '@angular/material/paginator';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatError, MatFormField, MatInput, MatLabel } from '@angular/material/input';

@Component({
  imports: [
    MatButton,
    RouterLink,
    MatCard,
    VndPipe,
    DatePipe,
    TransactionItem,
    MatPaginator,
    MatFormField,
    MatLabel,
    ReactiveFormsModule,
    MatError,
    MatInput,
  ],
  selector: 'app-account-detail',
  styleUrl: './account-detail.css',
  templateUrl: './account-detail.html',
})
export class AccountDetail implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly accountService = inject(AccountService);
  private readonly transactionService = inject(TransactionService);
  private readonly fb = inject(FormBuilder);

  protected readonly mode = signal<'withdraw' | 'transfer' | null>(null);
  protected readonly isSubmitting = signal(false);
  protected readonly actionErr = signal('');

  protected readonly accNum = this.route.snapshot.paramMap.get('accNum') ?? '';
  protected readonly account = signal<AccountResponse | null>(null);
  protected readonly canTransact = computed(() => this.account()?.status === 'ACTIVE');
  protected readonly transactions = signal<TransactionResponse[]>([]);

  protected readonly isLoadingAccount = signal(false);
  protected readonly isLoadingTx = signal(false);
  protected readonly errMessage = signal('');
  protected readonly pageIndex = signal(0);
  protected readonly pageSize = signal(10);
  protected readonly totalElement = signal(0);

  ngOnInit(): void {
    this.loadAccounts();
    this.loadTransactions();
  }

  private loadAccounts(): void {
    this.isLoadingAccount.set(true);
    this.errMessage.set('');
    this.accountService
      .getMyAccounts()
      .pipe(finalize(() => this.isLoadingAccount.set(false)))
      .subscribe({
        next: (list) => {
          const found = list.find((acc) => acc.accNum === this.accNum) ?? null;
          this.account.set(found);
        },
        error: (err: unknown) =>
          this.errMessage.set(this.getErrMessage(err, 'Không tải được thông tin tài khoản')),
      });
  }

  private loadTransactions(): void {
    this.isLoadingTx.set(true);
    this.transactionService
      .getHistory(this.accNum, this.pageIndex(), this.pageSize())
      .pipe(finalize(() => this.isLoadingTx.set(false)))
      .subscribe({
        next: (page) => {
          this.transactions.set(page.data);
          this.totalElement.set(page.totalElement);
          this.pageIndex.set(page.currentPage);
          this.pageSize.set(page.pageSize);
        },
        error: (err: unknown) =>
          this.errMessage.set(this.getErrMessage(err, 'Không tải được lịch sử giao dịch')),
      });
  }

  protected onPageChange(event: PageEvent): void {
    this.pageIndex.set(event.pageIndex);
    this.pageSize.set(event.pageSize);
    this.loadTransactions();
  }

  protected readonly txForm = this.fb.group({
    toAccNum: [''],
    amount: [null as number | null, [Validators.required, Validators.min(1)]],
    description: [''],
  });

  protected openMode(next: 'withdraw' | 'transfer'): void {
    this.actionErr.set('');
    if (this.mode() === next) {
      this.mode.set(null);
      return;
    }
    this.mode.set(next);
    this.txForm.reset();
  }

  protected submitTx(): void {
    if (!this.mode() || this.txForm.invalid) return;
    const toAccNum = this.txForm.value.toAccNum?.trim();
    const amount = this.txForm.value.amount;
    const description = this.txForm.value.description;
    if (!amount) return;
    if (this.mode() === 'transfer' && !toAccNum) {
      this.actionErr.set('Số tài khoản nhận không hợp lệ');
      return;
    }
    this.isSubmitting.set(true);
    this.actionErr.set('');

    const req =
      this.mode() === 'withdraw'
        ? this.transactionService.withdraw({
            accNum: this.accNum,
            amount: amount,
            description: description || undefined,
          })
        : this.transactionService.transfer({
            fromAccNum: this.accNum,
            toAccNum: toAccNum ?? '',
            amount: amount,
            description: description || undefined,
          });
    req.pipe(finalize(() => this.isSubmitting.set(false))).subscribe({
      next: () => {
        this.txForm.reset();
        this.mode.set(null);
        this.pageIndex.set(0);
        this.loadAccounts();
        this.loadTransactions();
      },
      error: (err: unknown) => this.actionErr.set(this.getErrMessage(err, 'Giao dịch thất bại')),
    });
  }

  private getErrMessage(err: unknown, fallback: string): string {
    if (err instanceof HttpErrorResponse) {
      const apiErr = err.error as ApiResponse<unknown> | undefined;
      return apiErr?.message ?? fallback;
    }
    return fallback;
  }
}
