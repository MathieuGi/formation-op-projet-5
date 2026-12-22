const user = {
  username: 'test',
  email: 'test@email.fr',
};

const updatedUser = {
  username: 'updated-user',
  email: 'updated@email.fr',
  password: 'Azer12!!',
};

describe('profile e2e', () => {
  const setupProfile = () => {
    cy.intercept('POST', '/api/auth/login', {
      statusCode: 200,
      body: { token: 'token' },
    }).as('login');
    cy.intercept('GET', '/api/posts/feed', {
      statusCode: 200,
      body: [],
    }).as('feed');
    cy.intercept('GET', '/api/user', {
      statusCode: 200,
      body: user,
    });
    cy.intercept('GET', '/api/topics/subscribed', {
      statusCode: 200,
      body: [],
    });

    cy.login();
    cy.wait('@login');
    cy.wait('@feed');
    cy.visit('/profile');
  };

  it('user should be able to update his profile', () => {
    cy.intercept('PUT', '/api/user', {
      statusCode: 200,
      body: { token: 'updated-token' },
    }).as('updateProfile');

    setupProfile();

    cy.get('input#username').clear().type(updatedUser.username);
    cy.get('input#email').clear().type(updatedUser.email);
    cy.get('input#password').type(updatedUser.password);
    cy.get('button[type="submit"]').click();

    cy.wait('@updateProfile').then(({ request, response }) => {
      expect(request.body).to.deep.equal(updatedUser);
      expect(response?.statusCode).to.eq(200);
    });
    cy.get('[role="status"]').should('contain.text', 'Profil mis à jour avec succès.');
    cy.window().its('localStorage.token').should('eq', 'updated-token');
  });

  it('user should see an error when profile update fails', () => {
    cy.intercept('PUT', '/api/user', {
      statusCode: 400,
      body: { message: 'Bad request' },
    }).as('updateProfileError');

    setupProfile();

    cy.get('input#username').clear().type(updatedUser.username);
    cy.get('input#email').clear().type(updatedUser.email);
    cy.get('input#password').type(updatedUser.password);
    cy.get('button[type="submit"]').click();

    cy.wait('@updateProfileError');
    cy.get('[role="alert"]')
      .should('be.visible')
      .and('contain.text', 'Une erreur est survenue lors de la mise à jour du profil.');
  });
});
