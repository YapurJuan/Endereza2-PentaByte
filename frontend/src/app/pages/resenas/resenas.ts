import { Component,OnInit } from '@angular/core';
import { CommonModule } from '@angular/common'; // 👈 Importante
import { FormsModule } from '@angular/forms';
import { ResenaService,MisResenasDTO } from '../../services/reseña.service';
import { AuthService } from '../../services/auth.service';
import { ToastrService } from 'ngx-toastr';

@Component({
  selector: 'app-resenas',
  standalone : true,
  imports: [CommonModule,   // Desbloquea directivas estructurales y filtros de fecha en el HTML
    FormsModule],
  templateUrl: './resenas.html',
  styleUrl: './resenas.css',
})
export class Resenas implements OnInit {

  listadoResenas: MisResenasDTO[] = [];
  cargando: boolean = true;
  estrellas: number[] = [1, 2, 3, 4, 5];

  // Variables idénticas al modal de "Dejar Reseña"
  modalFormularioResenaVisible: boolean = false;
  resenaParaEvaluar: any = null; // Guardará la reseña que se está editando
  puntajeSeleccionado: number = 0;
  puntajeHover: number = 0;
  comentarioResena: string = '';
  modalConfirmacionVisible: boolean = false;
  resenaParaEliminar: MisResenasDTO | null = null;

  constructor(private resenaService: ResenaService, private authService : AuthService ,    private toastr: ToastrService, 
) { }

  ngOnInit(): void {
    this.cargarHistorial();
  }

cargarHistorial(): void {
  this.cargando = true;

  // 1. Obtenemos el valor (su tipo es string | null)
  const dniUsuario = this.authService.obtenerDni();

  // 2. Control de seguridad: Si es null, cortamos la ejecución acá
  if (dniUsuario === null) {
    console.error('No se encontró el DNI en el token.');
    this.cargando = false;
    alert('Sesión inválida o expirada. Por favor, volvé a iniciar sesión.');
    return; // 👈 Al poner este return, aseguramos que abajo dniUsuario NUNCA sea null
  }
  console.log("DNI");
  console.log(dniUsuario);
  // 3. Acá TypeScript ya sabe con 100% de certeza que dniUsuario es un 'string' puro
  this.resenaService.obtenerMisResenas(dniUsuario).subscribe({
    next: (data) => {
      this.listadoResenas = data;
      this.cargando = false;
    },
    error: (err) => {
      console.error('Error al traer historial:', err);
      this.cargando = false;
    }
  });
}

  /**
   * Abre el modal y le CARGA los valores automáticamente
   */
  abrirModalModificar(resena: MisResenasDTO): void {
    this.resenaParaEvaluar = resena;
    
    // Auto-carga de datos existentes en el formulario interactivo
    this.puntajeSeleccionado = resena.valoracion; 
    this.comentarioResena = resena.descripcion;
    
    this.modalFormularioResenaVisible = true;
  }

  cerrarModalFormularioResena(): void {
    this.modalFormularioResenaVisible = false;
    this.resenaParaEvaluar = null;
    this.puntajeSeleccionado = 0;
    this.puntajeHover = 0;
    this.comentarioResena = '';
  }

  /**
   * SIMULACIÓN: Envía la actualización de manera local (Sin pegarle al PUT del servicio)
   */
  enviarResena(): void {
    if (this.puntajeSeleccionado === 0) {
      this.toastr.warning('Por favor, selecciona una calificación.', 'Atención');
      return;
    }

    const datosActualizados = {
      idReseña: this.resenaParaEvaluar.idReseña,
      descripcion: (this.comentarioResena || '').trim(),
      valoracion: this.puntajeSeleccionado
    };

    this.resenaService.modificarResena(datosActualizados).subscribe({
      next: () => {
        this.cerrarModalFormularioResena();
        this.cargarHistorial(); 
        // 🟢 Toast en vez de alert
        this.toastr.success('¡Tu reseña fue modificada con éxito!', 'Guardado'); 
      },
      error: (err) => {
        console.error('Error al modificar la reseña:', err);
        // 🔴 Toast en vez de alert
        this.toastr.error('No se pudieron guardar los cambios.', 'Error');
      }
    });
  }

  // Métodos interactivos para las estrellas Mercado Pago style
  seleccionarPuntaje(valor: number): void { this.puntajeSeleccionado = valor; }
  manejarHover(valor: number): void { this.puntajeHover = valor; }
  limpiarHover(): void { this.puntajeHover = 0; }

  /**
   * SIMULACIÓN: Elimina la reseña directamente de la vista local (Sin pegarle al DELETE del servicio)
   */
  ejecutarEliminar(): void {
    if (!this.resenaParaEliminar) return;

    this.resenaService.eliminarResena(this.resenaParaEliminar.idReseña).subscribe({
      next: () => {
        // 🟢 Reemplazamos el alert() por un Toast de Éxito
        this.toastr.success('La opinión fue eliminada correctamente.', '¡Listo!');
        
        this.cargarHistorial(); 
        this.cancelarEliminacion(); // Cerramos el modal emergente
      },
      error: (err) => {
        console.error('Error al intentar eliminar la reseña:', err);
        // 🔴 Reemplazamos el alert() por un Toast de Error
        this.toastr.error('Hubo un problema de conexión con el servidor.', 'Error');
        this.cancelarEliminacion();
      }
    });
  }
  confirmarEliminar(resena: MisResenasDTO): void {
    this.resenaParaEliminar = resena;
    this.modalConfirmacionVisible = true;
  }

  /** * Paso 2A: Si el usuario se arrepiente y cierra el modal 
   */
  cancelarEliminacion(): void {
    this.modalConfirmacionVisible = false;
    this.resenaParaEliminar = null;
  }
}