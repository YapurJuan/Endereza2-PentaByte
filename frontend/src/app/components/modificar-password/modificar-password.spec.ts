import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ModificarPassword } from './modificar-password';

describe('ModificarPassword', () => {
  let component: ModificarPassword;
  let fixture: ComponentFixture<ModificarPassword>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ModificarPassword],
    }).compileComponents();

    fixture = TestBed.createComponent(ModificarPassword);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
