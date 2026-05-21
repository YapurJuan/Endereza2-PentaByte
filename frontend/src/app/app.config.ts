import { ApplicationConfig, provideZoneChangeDetection, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter } from '@angular/router';
import { routes } from './app.routes';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { authInterceptor } from './services/auth.interceptor';
import { provideAnimations } from '@angular/platform-browser/animations';
import { provideNativeDateAdapter } from '@angular/material/core';
import { provideToastr } from 'ngx-toastr';

// 🚀 REGISTRO DEL IDIOMA PARA ARGENTINA
import { registerLocaleData } from '@angular/common';
import localeEsAr from '@angular/common/locales/es-AR';
import { LOCALE_ID } from '@angular/core';
registerLocaleData(localeEsAr, 'es-AR');

export const appConfig: ApplicationConfig = {
  providers: [
    // 1. Obligamos a Angular a estabilizar la zona de renderizado del navegador primero
    provideZoneChangeDetection({ eventCoalescing: true }),
    
    // 2. Cargamos las animaciones base del DOM antes que el Toast
    provideAnimations(), 
    provideNativeDateAdapter(), // Esto permite que el calendario use fechas estándar de JS
    
    // 3. Tus rutas y peticiones HTTP
    provideRouter(routes),
    provideHttpClient(
      withInterceptors([authInterceptor])
    ),
    
    // 4. El Toast al final para que cuando se cree, el inyector ya tenga las animaciones listas
    provideToastr({
      timeOut: 4000,
      positionClass: 'toast-top-right',
      preventDuplicates: true,
    }),
    provideBrowserGlobalErrorListeners(),

    // 🚀 LE AVISAMOS A ANGULAR QUE TRABAJE EN ESPAÑOL DE ARGENTINA:
    { provide: LOCALE_ID, useValue: 'es-AR' }
  ]
};