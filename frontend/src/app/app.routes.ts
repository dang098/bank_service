import { Routes } from '@angular/router';
import { Login } from './pages/login/login';
import { Accounts } from './pages/accounts/accounts';
import { AccountDetail } from './pages/account-detail/account-detail';
import { adminGuard, authGuard } from './guards/auth-guard';
import { AdminAccount } from './pages/admin-account/admin-account';

export const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },
  { path: 'login', component: Login },
  { path: 'accounts', component: Accounts, canActivate: [authGuard] },
  { path: 'accounts/:accNum', component: AccountDetail, canActivate: [authGuard] },
  { path: 'admin/accounts', component: AdminAccount, canActivate: [authGuard, adminGuard] },
];
