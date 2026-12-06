import { HttpInterceptorFn } from '@angular/common/http';
import { ApplicationRef, inject } from '@angular/core';
import { finalize } from 'rxjs';
import { environment } from './environment';

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const appRef = inject(ApplicationRef);
  const token = sessionStorage.getItem('chapathi_token');
  const authorizedRequest = token && request.url.startsWith(environment.apiUrl)
    ? request.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : request;

  // This app runs zoneless (no zone.js), so Angular does not re-render after HTTP
  // responses on its own. Refresh the view once each call finishes, after the
  // component's subscribe callbacks have updated its fields.
  return next(authorizedRequest).pipe(finalize(() => setTimeout(() => appRef.tick())));
};
