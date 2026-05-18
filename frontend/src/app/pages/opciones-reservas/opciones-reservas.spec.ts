import { ComponentFixture, TestBed } from '@angular/core/testing';

import { OpcionesReservas } from './opciones-reservas';

describe('OpcionesReservas', () => {
  let component: OpcionesReservas;
  let fixture: ComponentFixture<OpcionesReservas>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [OpcionesReservas],
    }).compileComponents();

    fixture = TestBed.createComponent(OpcionesReservas);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
