import { Component, computed, inject, signal } from '@angular/core';
import { MatCard } from '@angular/material/card';
import { FormsModule } from '@angular/forms';
import { MatFormField, MatInput, MatLabel, MatSuffix } from '@angular/material/input';
import { MatButton, MatIconButton } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth-service';
import { finalize } from 'rxjs';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  imports: [
    MatCard,
    FormsModule,
    MatFormField,
    MatLabel,
    MatInput,
    MatIconButton,
    MatSuffix,
    MatIcon,
    MatButton,
  ],
  selector: 'app-login',
  styleUrl: './login.css',
  templateUrl: './login.html',
})
export class Login {
  private readonly router = inject(Router);
  private readonly authService = inject(AuthService);
  protected userName = signal('');
  protected password = signal('');
  protected readonly showPassword = signal(false);

  protected readonly errMessage = signal('');
  protected readonly isLoading = signal(false);

  protected readonly canSubmit = computed(
    () => this.userName().trim().length >= 2 && this.password().length >= 2,
  );

  protected togglePassword(): void {
    this.showPassword.update((value) => !value);
  }

  protected onSubmit(): void {
    if (this.isLoading()) return;

    this.errMessage.set('');
    if (!this.canSubmit()) {
      this.errMessage.set('Sai tên đăng nhập hoặc mật khẩu !');
      return;
    }
    this.isLoading.set(true);
    this.authService
      .login(this.userName().trim(), this.password())
      .pipe(finalize(() => this.isLoading.set(false)))
      .subscribe({
        next: () => {
          const target = this.authService.isAdmin() ? '/admin/accounts' : '/accounts';
          void this.router.navigate([target]);
        },
        error: (err: unknown) => {
          if (err instanceof HttpErrorResponse && (err.status === 401 || err.status === 400)) {
            this.errMessage.set('Sai tên đăng nhập hoặc mật khẩu');
            return;
          }
          this.errMessage.set('Đăng nhập thất bại');
        },
      });
  }
}
