import { HttpInterceptorFn } from '@angular/common/http';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  // 1. Buscamos el token en el 'baúl' (LocalStorage)
  const token = localStorage.getItem('token_endereza2');
  
  console.log('Interceptor HTTP - URL:', req.url);
  console.log('Interceptor HTTP - Token encontrado:', !!token);

  // 2. Si el token existe, clonamos la petición y le pegamos la cabecera
  if (token) {
    console.log('Interceptor HTTP - Pegando Token a la petición');
    const cloned = req.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`
      }
    });
    return next(cloned);
  }

  // 3. Si no hay token (ej: registro o login), la petición sigue su curso normal
  return next(req);
};
