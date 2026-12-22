import { NgOptimizedImage } from '@angular/common';
import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  imports: [RouterLink, NgOptimizedImage],
  selector: 'mdd-landing',
  styleUrl: './landing.scss',
  templateUrl: './landing.html',
})
export class Landing {}
