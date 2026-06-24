import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ModificarDatos } from './modificar-datos';

describe('ModificarDatos', () => {
  let component: ModificarDatos;
  let fixture: ComponentFixture<ModificarDatos>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ModificarDatos],
    }).compileComponents();

    fixture = TestBed.createComponent(ModificarDatos);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
