import { Component } from '@angular/core';
import { MatDivider } from '@angular/material/divider';
import { SubscribedList } from '@feature/topic/components/subscribed-list/subscribed-list';
import { UserForm } from '@feature/user/components/user-form/user-form';

@Component({
  imports: [UserForm, MatDivider, SubscribedList],
  selector: 'mdd-profile',
  styleUrl: './profile.scss',
  templateUrl: './profile.html',
})
export class Profile {}
