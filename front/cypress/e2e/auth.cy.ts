describe('template spec', () => {
  beforeEach(() => {
    cy.clearLocalStorage();
  });

  it('Log in successfully and navigate to /posts', () => {
    cy.intercept('POST', '/api/auth/login').as('login');
    cy.intercept('GET', '/api/posts/feed', []).as('feed');

    cy.login();

    cy.wait('@login').then(({ request, response }) => {
      expect(request.body).to.deep.equal({
        identifier: 'test@email.fr',
        password: 'Azer12!!',
      });

      expect(response, 'réponse de login').to.exist;
      expect(response!.statusCode).to.eq(200);
      expect(response!.body.token).to.be.a('string').and.not.be.empty;
    });

    cy.url().should('include', '/posts');
  });

  it('Register and navigate to posts', () => {
    cy.intercept('POST', '/api/auth/register', { token: 'token' }).as('register');
    cy.intercept('GET', '/api/posts/feed', []).as('feed');

    cy.visit('http://localhost:4200/');

    cy.get('[data-testid="register"]').click();
    cy.get('input[id=username]').type('test');
    cy.get('input[id=email]').type('test@email.fr');
    cy.get('input[id=password]').type('Azer12!!', { log: false });
    cy.get('button[type="submit"]').click();

    cy.wait('@register').then(({ request, response }) => {
      expect(request.body).to.deep.equal({
        username: 'test',
        email: 'test@email.fr',
        password: 'Azer12!!',
      });

      expect(response, 'réponse de register').to.exist;
      expect(response!.statusCode).to.eq(200);
      expect(response!.body.token).to.be.a('string').and.not.be.empty;
    });

    cy.url().should('include', '/posts');
  });

  it('Displays an authentication error when login fails', () => {
    cy.intercept('POST', '/api/auth/login', {
      statusCode: 401,
      body: { code: 'AUTHENTICATION_ERROR' },
    }).as('loginError');

    cy.login();

    cy.wait('@loginError');
    cy.get('[data-testid="error-msg"]')
      .should('be.visible')
      .and('contain.text', 'Identifiant ou mot de passe incorrecte');
    cy.url().should('include', '/auth/login');
  });

  it('Rejects a password that does not match the required format', () => {
    cy.visit('http://localhost:4200/');
    cy.get('[data-testid="register"]').click();
    cy.get('input[id=username]').type('test');
    cy.get('input[id=email]').type('test@email.fr');
    cy.get('input[id=password]').type('password1').blur();

    cy.get('input[id=password]').should('have.attr', 'aria-invalid', 'true');
    cy.get('ul.error-list').should(
      'contain.text',
      'Le mot de passe doit contenir au moins une lettre majuscule, un chiffre et un caractère spécial.',
    );
    cy.get('button[type="submit"]').should('be.disabled');
  });

  it('Redirects unauthenticated users from /posts to the landing page', () => {
    cy.visit('http://localhost:4200/posts');

    cy.url().should('eq', 'http://localhost:4200/');
    cy.get('[data-testid="login"]').should('be.visible');
  });

  it('Logs out and redirects to the landing page', () => {
    cy.intercept('POST', '/api/auth/login').as('login');
    cy.intercept('GET', '/api/posts/feed', []).as('feed');

    cy.login();
    cy.wait('@login');
    cy.location('pathname').should('eq', '/posts');

    cy.get('[data-testid="logout"]').click();

    cy.location('pathname').should('eq', '/');
    cy.window().its('localStorage.token').should('be.undefined');
  });

  it('Displays the generic server error when login fails', () => {
    cy.intercept('POST', '/api/auth/login', {
      statusCode: 500,
      body: { message: 'Internal server error' },
    }).as('loginError');

    cy.login();
    cy.wait('@loginError');

    cy.get('[data-testid="error-msg"]')
      .should('be.visible')
      .and('contain.text', 'Une erreur est survenue lors de la connexion');
    cy.location('pathname').should('eq', '/auth/login');
  });

  it('Redirects a logged-in user from the landing page to /posts', () => {
    cy.intercept('POST', '/api/auth/login').as('login');
    cy.intercept('GET', '/api/posts/feed', []).as('feed');

    cy.login();
    cy.wait('@login');
    cy.location('pathname').should('eq', '/posts');

    cy.visit('http://localhost:4200/');

    cy.location('pathname').should('eq', '/posts');
  });
});
