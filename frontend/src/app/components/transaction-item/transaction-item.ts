import { Component, computed, input } from '@angular/core';
import { TransactionResponse } from '../../models/transaction-model';
import { DatePipe } from '@angular/common';
import { VndPipe } from '../../pipes/vnd-pipe';

@Component({
  imports: [DatePipe, VndPipe],
  selector: 'app-transaction-item',
  styleUrl: './transaction-item.css',
  templateUrl: './transaction-item.html',
})
export class TransactionItem {
  readonly transaction = input.required<TransactionResponse>();
  readonly currentAccNum = input.required<string>();
  protected readonly isMoneyOut = computed(
    () => this.transaction().fromAccNum === this.currentAccNum(),
  );
}
