import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RealizarSuscripcion } from './realizar-suscripcion';

describe('RealizarSuscripcion', () => {
  let component: RealizarSuscripcion;
  let fixture: ComponentFixture<RealizarSuscripcion>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RealizarSuscripcion],
    }).compileComponents();

    fixture = TestBed.createComponent(RealizarSuscripcion);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
