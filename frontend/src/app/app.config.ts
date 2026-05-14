import { ApplicationConfig, provideZoneChangeDetection } from '@angular/core';
import { provideRouter } from '@angular/router';
import { routes } from './app.routes';
import { provideHttpClient } from '@angular/common/http';
import { provideAnimations } from '@angular/platform-browser/animations'; // <-- Volvemos al clásico
import { provideToastr } from 'ngx-toastr';

export const appConfig: ApplicationConfig = {
  providers: [
    // 1. Obligamos a Angular a estabilizar la zona de renderizado del navegador primero
    provideZoneChangeDetection({ eventCoalescing: true }),
    
    // 2. Cargamos las animaciones base del DOM antes que el Toast
    provideAnimations(), 
    
    // 3. Tus rutas y peticiones HTTP
    provideRouter(routes),
    provideHttpClient(),
    
    // 4. El Toast al final para que cuando se cree, el inyector ya tenga las animaciones listas
    provideToastr({
      timeOut: 4000,
      positionClass: 'toast-top-right',
      preventDuplicates: true,
    }),
  ]
};