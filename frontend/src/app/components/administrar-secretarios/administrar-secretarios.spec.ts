import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AdministrarSecretarios } from './administrar-secretarios';

describe('AdministrarSecretarios', () => {
  let component: AdministrarSecretarios;
  let fixture: ComponentFixture<AdministrarSecretarios>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AdministrarSecretarios],
    }).compileComponents();

    fixture = TestBed.createComponent(AdministrarSecretarios);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
