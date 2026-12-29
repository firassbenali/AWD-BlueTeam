/** Adresses vues par le navigateur. Les appels /api passent par la Gateway (proxy nginx ou ng serve). */
export const config = {
  keycloak: {
    url: 'http://localhost:8180',
    realm: 'AutoLocKeycloak',
    clientId: 'gateway',
  },
  api: '/api',
};
