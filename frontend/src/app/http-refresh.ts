import { Injectable } from '@angular/core';
import { Subject } from 'rxjs';

/**
 * Emits after every HTTP call completes (success or error).
 * The app runs zoneless with Angular's default OnPush change detection, so components that keep
 * their state in plain fields subscribe to this and call markForCheck() to re-render.
 */
@Injectable({ providedIn: 'root' })
export class HttpRefresh {
  readonly completed = new Subject<void>();
}
