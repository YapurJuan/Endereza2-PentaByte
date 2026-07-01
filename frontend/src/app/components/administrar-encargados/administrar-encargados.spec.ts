import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AdministrarEncargados } from './administrar-encargados';

describe('AdministrarEncargados', () => {
  let component: AdministrarEncargados;
  let fixture: ComponentFixture<AdministrarEncargados>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AdministrarEncargados],
    }).compileComponents();

    fixture = TestBed.createComponent(AdministrarEncargados);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
