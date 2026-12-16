import { ComponentFixture, TestBed } from '@angular/core/testing';
import { SubscribedList } from './subscribed-list';

describe('SubscribedList', () => {
  let component: SubscribedList;
  let fixture: ComponentFixture<SubscribedList>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SubscribedList],
    }).compileComponents();

    fixture = TestBed.createComponent(SubscribedList);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
