import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { finalize } from 'rxjs';
import { environment } from './environment';
import { HttpRefresh } from './http-refresh';

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const refresh = inject(HttpRefresh);
  const token = sessionStorage.getItem('chapathi_token');
  const authorizedRequest = token && request.url.startsWith(environment.apiUrl)
    ? request.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : request;

  // finalize runs after the caller's next/error callbacks, so the component has already
  // updated its fields when it is told to re-render.
  return next(authorizedRequest).pipe(finalize(() => refresh.completed.next()));
};
