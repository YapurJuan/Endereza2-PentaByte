import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AdministrarActividad } from './administrar-actividad';

describe('AdministrarActividad', () => {
  let component: AdministrarActividad;
  let fixture: ComponentFixture<AdministrarActividad>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AdministrarActividad],
    }).compileComponents();

    fixture = TestBed.createComponent(AdministrarActividad);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
