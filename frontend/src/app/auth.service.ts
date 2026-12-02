import { Injectable } from '@angular/core';
import Keycloak, { KeycloakProfile } from 'keycloak-js';
import { environment } from '../environments/environment';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly keycloak = new Keycloak(environment.keycloak);
  profile?: KeycloakProfile;

  async init(): Promise<void> {
    if (!environment.authEnabled) return;
    const authenticated = await this.keycloak.init({
      onLoad: 'check-sso',
      pkceMethod: 'S256',
      checkLoginIframe: false
    });
    if (authenticated) this.profile = await this.keycloak.loadUserProfile();
  }

  get authenticated(): boolean {
    return !environment.authEnabled || Boolean(this.keycloak.authenticated);
  }

  get accountName(): string {
    return this.profile?.firstName
      ? `${this.profile.firstName} ${this.profile.lastName ?? ''}`.trim()
      : this.profile?.username ?? '';
  }

  login(): Promise<void> {
    return this.keycloak.login({ redirectUri: window.location.origin });
  }

  logout(): Promise<void> {
    return this.keycloak.logout({ redirectUri: window.location.origin });
  }

  async token(): Promise<string | undefined> {
    if (!environment.authEnabled || !this.keycloak.authenticated) return undefined;
    await this.keycloak.updateToken(30);
    return this.keycloak.token;
  }
}
