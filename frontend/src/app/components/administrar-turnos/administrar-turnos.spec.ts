import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AdministrarTurnos } from './administrar-turnos';

describe('AdministrarTurnos', () => {
  let component: AdministrarTurnos;
  let fixture: ComponentFixture<AdministrarTurnos>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AdministrarTurnos],
    }).compileComponents();

    fixture = TestBed.createComponent(AdministrarTurnos);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
