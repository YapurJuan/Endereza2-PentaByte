import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RealizarPackReservas } from './realizar-pack-reservas';

describe('RealizarPackReservas', () => {
  let component: RealizarPackReservas;
  let fixture: ComponentFixture<RealizarPackReservas>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RealizarPackReservas],
    }).compileComponents();

    fixture = TestBed.createComponent(RealizarPackReservas);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
