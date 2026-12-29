export type AccountStatus = 'ACTIVE' | 'LOCKED' | 'CLOSED';
export interface AccountResponse {
  id: string;
  accNum: string;
  balance: number;
  status: AccountStatus;
  creatAt: string;
  customerId: string;
}
