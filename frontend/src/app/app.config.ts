import { ApplicationConfig, provideZoneChangeDetection, LOCALE_ID } from '@angular/core';
import { provideRouter } from '@angular/router';
import { routes } from './app.routes';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideAnimations } from '@angular/platform-browser/animations';
import { provideNativeDateAdapter } from '@angular/material/core';
import { provideToastr } from 'ngx-toastr';
import { authInterceptor } from './interceptors/auth.interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    // 1. Optimización de renderizado
    provideZoneChangeDetection({ eventCoalescing: true }),
    
    // 2. Rutas y Comunicación HTTP
    provideRouter(routes),
    provideHttpClient(withInterceptors([authInterceptor])),
    
    // 3. Animaciones y Soporte para Calendario (Material)
    provideAnimations(), 
    provideNativeDateAdapter(), 

    // 4. Configuración de Notificaciones (Toastr)
    provideToastr({
      timeOut: 4000,
      positionClass: 'toast-top-right',
      preventDuplicates: true,
    }),

    // 5. Localización
    { provide: LOCALE_ID, useValue: 'es-AR' }
  ]
};