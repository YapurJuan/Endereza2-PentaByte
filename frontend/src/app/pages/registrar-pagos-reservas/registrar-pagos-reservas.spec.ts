import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RegistrarPagosReservas } from './registrar-pagos-reservas';

describe('RegistrarPagosReservas', () => {
  let component: RegistrarPagosReservas;
  let fixture: ComponentFixture<RegistrarPagosReservas>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RegistrarPagosReservas],
    }).compileComponents();

    fixture = TestBed.createComponent(RegistrarPagosReservas);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
