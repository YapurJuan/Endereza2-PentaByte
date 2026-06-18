import { Component,OnInit } from '@angular/core';
import { CommonModule } from '@angular/common'; // 👈 Importante
import { FormsModule } from '@angular/forms';
import { ResenaService,MisResenasDTO } from '../../services/reseña.service';
import { AuthService } from '../../services/auth.service';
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

  constructor(private resenaService: ResenaService, private authService : AuthService ) { }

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
      alert('Por favor, selecciona una calificación.');
      return;
    }

    // 1. Armamos el DTO exactamente como lo espera ModificarReseñaDto en Java
    const datosActualizados = {
      idReseña: this.resenaParaEvaluar.idReseña, // El ID ahora viaja en el body
      descripcion: (this.comentarioResena || '').trim(),
      valoracion: this.puntajeSeleccionado       // Usamos 'valoracion' en vez de 'puntos'
    };

    // 2. Le pegamos al servicio
    this.resenaService.modificarResena(datosActualizados).subscribe({
      next: (respuesta) => {
        console.log('Respuesta del servidor:', respuesta);
        
        this.cerrarModalFormularioResena();
        
        // 3. Volvemos a traer el historial desde la base de datos para ver los cambios reales
        this.cargarHistorial(); 
        
        alert('¡Tu reseña fue modificada con éxito!'); 
      },
      error: (err) => {
        console.error('Error al modificar la reseña:', err);
        alert('Hubo un problema al guardar los cambios en el servidor.');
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
  confirmarEliminar(resena: MisResenasDTO): void {
    if (confirm(`¿Eliminar reseña de "${resena.actividad}"?`)) {
      // Filtramos la lista para remover la tarjeta reactivamente de la pantalla
      this.listadoResenas = this.listadoResenas.filter(r => r.idReseña !== resena.idReseña);
      console.log('[SIMULACIÓN] Reseña con ID ' + resena.idReseña + ' eliminada de la vista.');
      alert('Reseña eliminada correctamente (Simulación).');
    }
  }
}