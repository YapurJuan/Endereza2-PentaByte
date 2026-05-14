import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideAnimations } from '@angular/platform-browser/animations';
import { provideToastr } from 'ngx-toastr';
import { routes } from './app.routes';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes), // <-- Acá estaba faltando la coma
    provideAnimations(),
    provideToastr({
      timeOut: 3000, // Cuánto tiempo dura en pantalla (3 segundos)
      positionClass: 'toast-bottom-right', // Dónde aparece
      preventDuplicates: true, // Evita que se amontonen muchos mensajes iguales
    }),
  ]
};