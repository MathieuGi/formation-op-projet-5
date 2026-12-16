import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MddHeader } from './mdd-header';

describe('MddHeader', () => {
  let component: MddHeader;
  let fixture: ComponentFixture<MddHeader>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MddHeader],
    }).compileComponents();

    fixture = TestBed.createComponent(MddHeader);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
