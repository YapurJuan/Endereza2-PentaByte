import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ListarReembolsos } from './listar-reembolsos';

describe('ListarReembolsos', () => {
  let component: ListarReembolsos;
  let fixture: ComponentFixture<ListarReembolsos>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ListarReembolsos],
    }).compileComponents();

    fixture = TestBed.createComponent(ListarReembolsos);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
