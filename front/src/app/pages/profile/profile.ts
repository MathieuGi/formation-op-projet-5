import { Component } from '@angular/core';
import { MatDivider } from '@angular/material/divider';
import { SubscribedList } from '@feature/topic/components/subscribed-list/subscribed-list';
import { Form } from '@feature/user/components/form/form';

@Component({
  imports: [Form, MatDivider, SubscribedList],
  selector: 'mdd-profile',
  styleUrl: './profile.scss',
  templateUrl: './profile.html',
})
export class Profile {}
