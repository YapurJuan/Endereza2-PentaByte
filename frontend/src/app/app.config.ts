import { ApplicationConfig, provideZoneChangeDetection, LOCALE_ID } from '@angular/core';
import { provideRouter } from '@angular/router';
import { routes } from './app.routes';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideAnimations } from '@angular/platform-browser/animations';
import { provideNativeDateAdapter } from '@angular/material/core';
import { provideToastr } from 'ngx-toastr';
import { authInterceptor } from './interceptors/auth.interceptor';
import { provideCharts, withDefaultRegisterables } from 'ng2-charts';


// 🇦🇷 IMPORTANTE: Importar y registrar los datos regionales de Argentina
import localeEsAr from '@angular/common/locales/es-AR';
import { registerLocaleData } from '@angular/common';

// Ejecutamos el registro antes de declarar la configuración
registerLocaleData(localeEsAr, 'es-AR');

export const appConfig: ApplicationConfig = {
  providers: [
    // 1. Optimización de renderizado
    provideZoneChangeDetection({ eventCoalescing: true }),
    
    // 2. Rutas y Comunicación HTTP (con tu Interceptor de tokens)
    provideRouter(routes),
    provideCharts(withDefaultRegisterables()),
    provideHttpClient(
      withInterceptors([authInterceptor])
    ),
    
    // 3. Animaciones y Soporte para Calendario (Material)
    provideAnimations(), 
    provideNativeDateAdapter(), 

    // 4. Configuración de Notificaciones (Toastr)
    provideToastr({
      timeOut: 4000,
      positionClass: 'toast-top-right',
      preventDuplicates: true,
    }),

    // 5. Localización: Le avisamos a Angular que trabaje en Español de Argentina
    { provide: LOCALE_ID, useValue: 'es-AR' }
  ]
};