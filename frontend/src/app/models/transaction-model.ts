export type TransactionType = 'DEPOSIT' | 'WITHDRAW' | 'TRANSFER';
export type TransactionStatus = 'SUCCESS' | 'FAILED';

export interface TransactionResponse {
  id: string;
  refCode: string;
  transactionType: TransactionType;
  status: TransactionStatus;
  fromAccNum: string | null;
  toAccNum: string | null;
  amount: number;
  description: string | null;
  createdAt: string;
}
