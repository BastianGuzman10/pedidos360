import { Injectable } from '@angular/core';
import { CanActivate } from '@angular/router';
import { AuthService } from './auth.service';

@Injectable({ providedIn: 'root' })
export class AuthGuard implements CanActivate {
  constructor(private readonly auth: AuthService) {}

  canActivate(): boolean {
    if (this.auth.authenticated) return true;
    void this.auth.login();
    return false;
  }
}
