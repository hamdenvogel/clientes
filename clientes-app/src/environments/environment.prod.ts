export const environment = {
  production: true,
  apiURLBase: 'https://clientes-hvogel-api.herokuapp.com',
  clientId: 'my-angular-app',
  // Injete o segredo no pipeline/build; não versionar valor real.
  clientSecret: 'change-me',
  obterTokenUrl: '/api/auth/signin'
};
