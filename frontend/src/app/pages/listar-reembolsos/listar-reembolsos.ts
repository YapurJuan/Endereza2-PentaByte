import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ReembolsoService } from '../../services/reembolso.service';
import { ClienteService } from '../../services/Cliente.service';
import { Reembolso } from '../../models/reembolso.model';
import { Cliente } from '../../models/Cliente.model';
import { ToastrService } from 'ngx-toastr';
import { forkJoin, of } from 'rxjs';

// Extendemos localmente la interfaz para asociarle los datos del afiliado real
export interface ReembolsoVista extends Reembolso {
  nombreCompletoCliente?: string;
  dniCliente?: string;
}

@Component({
  selector: 'app-listar-reembolsos',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './listar-reembolsos.html',
  styleUrl: './listar-reembolsos.css',
})
export class ListarReembolsos implements OnInit {
  
  reembolsosTotales: ReembolsoVista[] = [];
  reembolsosFiltrados: ReembolsoVista[] = [];
  
  filtroEstadoPago: string = 'TODOS'; 
  ordenFecha: string = 'RECIENTE';    
  dniBusqueda: string = '';
  mensajeInfo: string = '';

  reembolsoSeleccionado: ReembolsoVista | null = null;
  nuevoEstadoSeleccionado: boolean | null = null;
  mostrarModalConfirmacion: boolean = false;
  dropdownAbiertoId: number | null = null;

  constructor(
    private reembolsoService: ReembolsoService,
    private clienteService: ClienteService, // Inyectamos el servicio que pasaste
    private toastr: ToastrService
  ) {}

  ngOnInit(): void {
    this.cargarTodosLosReembolsos();
  }

  cargarTodosLosReembolsos(): void {
    this.mensajeInfo = '';
    this.reembolsoService.listarReembolsos().subscribe({
      next: (data) => {
        this.enriquecerReembolsosConClientes(data);
      },
      error: () => {
        this.toastr.error('Error al conectar con el servidor.', 'Error');
        this.limpiarFiltros();
      }
    });
  }

  buscarPorDni(): void {
    if (!this.dniBusqueda.trim()) {
      this.cargarTodosLosReembolsos();
      return;
    }

    this.mensajeInfo = '';
    this.reembolsoService.listarReembolsosPorDni(this.dniBusqueda).subscribe({
      next: (data) => {
        if (data.length === 0) {
          this.reembolsosFiltrados = data;
          this.mensajeInfo = 'No hay reembolsos registrados para el usuario ingresado.';
        } else {
          this.enriquecerReembolsosConClientes(data);
        }
      },
      error: () => {
        this.toastr.error('Error. El DNI ingresado no corresponde a un usuario registrado.', 'Búsqueda Fallida');
        this.limpiarFiltros();
      }
    });
  }

  /**
   * Mapea los IDs provenientes del DTO hacia objetos Cliente legibles
   */
  private enriquecerReembolsosConClientes(reembolsos: Reembolso[]): void {
    const listaModificada: ReembolsoVista[] = reembolsos.map(r => ({ ...r }));
    
    // Obtenemos los IDs de clientes únicos para no pedir el mismo 2 veces
    const idsUnicos = Array.from(new Set(
      listaModificada
        .map(r => r.reserva?.clienteId || r.suscripcion?.clienteId)
        .filter((id): id is number => id !== undefined && id !== null)
    ));

    if (idsUnicos.length === 0) {
      this.reembolsosTotales = listaModificada;
      this.aplicarFiltrosYOrden();
      return;
    }

    // Armamos las peticiones paralelas para resolver los IDs en nombres de personas
    const peticiones = idsUnicos.map(id => this.clienteService.obtenerPorId(id));

    forkJoin(peticiones).subscribe({
      next: (clientes: Cliente[]) => {
        // Mapeamos los resultados para asociarlos rápidamente
        const mapaClientes = new Map<number, Cliente>();
        clientes.forEach(c => {
          if (c.id) mapaClientes.set(c.id, c);
        });

        // Enriquecemos la lista que va a la vista
        listaModificada.forEach(reembolso => {
          const cId = reembolso.reserva?.clienteId || reembolso.suscripcion?.clienteId;
          if (cId && mapaClientes.has(cId)) {
            const cliente = mapaClientes.get(cId);
            // Suponiendo la estructura típica cliente.persona.nombre
            if (cliente && cliente.persona) {
              reembolso.nombreCompletoCliente = `${cliente.persona.apellido}, ${cliente.persona.nombre}`;
              reembolso.dniCliente = cliente.persona.dni;
            }
          }
        });

        this.reembolsosTotales = listaModificada;
        this.aplicarFiltrosYOrden();
      },
      error: () => {
        // Fallback preventivo si falla la asociación: muestra la lista base sin romper el flujo
        this.reembolsosTotales = listaModificada;
        this.aplicarFiltrosYOrden();
      }
    });
  }

  aplicarFiltrosYOrden(): void {
    this.mensajeInfo = '';
    let resultado = [...this.reembolsosTotales];

    if (this.filtroEstadoPago === 'PAGADO') {
      resultado = resultado.filter(r => r.pagado === true);
    } else if (this.filtroEstadoPago === 'PENDIENTE') {
      resultado = resultado.filter(r => r.pagado === false);
    }

    resultado.sort((a, b) => {
      const fechaA = new Date(a.fechaCreacion).getTime();
      const fechaB = new Date(b.fechaCreacion).getTime();
      return this.ordenFecha === 'RECIENTE' ? fechaB - fechaA : fechaA - fechaB;
    });

    this.reembolsosFiltrados = resultado;

    if (this.reembolsosFiltrados.length === 0) {
      this.mensajeInfo = 'No hay reembolsos registrados en el sistema.';
    }
  }

  // 1. Cambiá la acción del botón de reset en el método para que limpie localmente:
  resetearFiltros(): void {
    this.filtroEstadoPago = 'TODOS';
    this.ordenFecha = 'RECIENTE';
    this.dniBusqueda = '';
    this.mensajeInfo = '';
    
    // Si el usuario había buscado un DNI específico, quizás quieras recuperar la lista completa general.
    // En ese caso, descomentá la línea de abajo para volver a llamar al backend. 
    // Si no, simplemente re-aplica los filtros sobre lo que ya está en pantalla:
    this.cargarTodosLosReembolsos(); 
  }

  // 2. Asegurate de que el método limpiarFiltros limpie estructuralmente las listas si ocurre un error drástico:
  limpiarFiltros(): void {
    this.filtroEstadoPago = 'TODOS';
    this.ordenFecha = 'RECIENTE';
    this.dniBusqueda = '';
    this.reembolsosFiltrados = [];
    this.reembolsosTotales = [];
    this.mensajeInfo = '';
  }

  toggleDropdown(id: number, event: Event): void {
    event.stopPropagation(); // Evita que se propague el click
    this.dropdownAbiertoId = this.dropdownAbiertoId === id ? null : id;
  }

  // Se ejecuta al elegir una opción del menú flotante
  seleccionarNuevoEstado(reembolso: ReembolsoVista, cambiarAPagado: boolean): void {
    this.dropdownAbiertoId = null; // Cerramos el menú

    // Si el estado seleccionado es igual al que ya tiene, no hacemos nada
    if (reembolso.pagado === cambiarAPagado) {
      return;
    }

    // Guardamos temporalmente el reembolso y el estado al que queremos cambiar
    this.reembolsoSeleccionado = reembolso;
    this.nuevoEstadoSeleccionado = cambiarAPagado;
    this.mostrarModalConfirmacion = true;
  }

  cancelarCambioEstado(): void {
    this.mostrarModalConfirmacion = false;
    this.reembolsoSeleccionado = null;
    this.nuevoEstadoSeleccionado = null;
  }

  confirmarCambioEstado(): void {
    if (!this.reembolsoSeleccionado) return;

    const idReembolso = this.reembolsoSeleccionado.id;

    this.reembolsoService.cambiarEstadoPago(idReembolso).subscribe({
      next: (response) => {
        console.log('Éxito:', response);
        let mensajeExito = response.mensaje || 'Estado actualizado correctamente.';
        this.toastr.success(mensajeExito, 'Cambio registrado');
        this.mostrarModalConfirmacion = false;
        
        // Actualizamos localmente el estado para no tener que recargar toda la lista desde la API
        if (this.reembolsoSeleccionado) {
          this.reembolsoSeleccionado.pagado = !this.reembolsoSeleccionado.pagado;
        }

        // Limpiamos referencias
        this.reembolsoSeleccionado = null;
        this.nuevoEstadoSeleccionado = null;

        // Volvemos a aplicar filtros por si el estado actual ya no machea con el filtro activo
        this.aplicarFiltrosYOrden();
      },
      error: (err) => {
        console.error(err);
        // Captura el Map.of("error", e.getMessage()) que configuramos en el catch del controlador de Java
        const mensajeBackend = err.error?.error || 'No se pudo actualizar el estado de pago del reembolso.';
        this.toastr.error(mensajeBackend, 'Error');
        this.cancelarCambioEstado();
      }
    });
  }
}