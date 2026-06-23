import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GenerarLinkRecuperacion } from './generar-link-recuperacion';

describe('GenerarLinkRecuperacion', () => {
  let component: GenerarLinkRecuperacion;
  let fixture: ComponentFixture<GenerarLinkRecuperacion>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [GenerarLinkRecuperacion],
    }).compileComponents();

    fixture = TestBed.createComponent(GenerarLinkRecuperacion);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
