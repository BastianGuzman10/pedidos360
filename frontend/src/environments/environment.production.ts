const host = typeof window === 'undefined' ? 'localhost' : window.location.hostname;

export const environment = {
  production: true,
  authEnabled: true,
  apiUrl: '/api',
  keycloak: {
    url: `http://${host}:8088`,
    realm: 'pedidos360',
    clientId: 'pedidos360-frontend'
  }
};
