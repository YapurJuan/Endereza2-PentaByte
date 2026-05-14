import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { ReservaClienteComponent } from './reserva-cliente'; // <-- Cambiado de ReservaCliente a ReservaClienteComponent

describe('ReservaClienteComponent', () => {
  let component: ReservaClienteComponent;
  let fixture: ComponentFixture<ReservaClienteComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ReservaClienteComponent], // Tu componente standalone va aquí
      providers: [provideHttpClient()]    // Le inyectamos el cliente HTTP simulado para que no falle la prueba
    })
    .compileComponents();

    fixture = TestBed.createComponent(ReservaClienteComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});