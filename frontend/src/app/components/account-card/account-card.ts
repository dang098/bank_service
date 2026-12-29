import { Component, input } from '@angular/core';
import { AccountResponse } from '../../models/account-model';
import { MatCard } from '@angular/material/card';
import { VndPipe } from '../../pipes/vnd-pipe';
import { DatePipe } from '@angular/common';
import { MatButton } from '@angular/material/button';
import { RouterLink } from '@angular/router';

@Component({
  imports: [MatCard, VndPipe, DatePipe, MatButton, RouterLink],
  selector: 'app-account-card',
  styleUrl: './account-card.css',
  templateUrl: './account-card.html',
})
export class AccountCard {
  readonly account = input.required<AccountResponse>();
}
