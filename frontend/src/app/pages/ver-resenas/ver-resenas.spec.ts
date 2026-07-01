import { ComponentFixture, TestBed } from '@angular/core/testing';

import { VerResenasComponent } from './ver-resenas';

describe('VerResenas', () => {
  let component: VerResenasComponent;
  let fixture: ComponentFixture<VerResenasComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [VerResenasComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(VerResenasComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
