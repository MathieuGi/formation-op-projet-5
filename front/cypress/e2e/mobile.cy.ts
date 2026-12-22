const loginToPosts = () => {
  cy.intercept('POST', '/api/auth/login', {
    statusCode: 200,
    body: { token: 'token' },
  }).as('login');
  cy.intercept('GET', '/api/posts/feed', {
    statusCode: 200,
    body: [],
  }).as('feed');

  cy.login();
  cy.wait('@login');
  cy.wait('@feed');
};

describe('mobile navigation e2e', () => {
  beforeEach(() => {
    cy.viewport(375, 667);
    cy.clearLocalStorage();
  });

  it('should open and close the mobile menu', () => {
    loginToPosts();

    cy.get('[data-testid="menu-toggle"]').click();
    cy.get('[data-testid="menu-toggle"]').should('have.attr', 'aria-expanded', 'true');
    cy.get('[data-testid="menu-backdrop"]').should('be.visible');
    cy.get('#header-drawer').should('be.visible');

    cy.get('[data-testid="menu-backdrop"]').click();
    cy.get('[data-testid="menu-toggle"]').should('have.attr', 'aria-expanded', 'false');
    cy.get('#header-drawer').should('not.exist');
  });

  it('should display all menu elements in the mobile menu', () => {
    loginToPosts();

    cy.get('[data-testid="menu-toggle"]').click();
    cy.get('#header-drawer').within(() => {
      cy.get('[data-testid="mobile-logout"]').should('be.visible');
      cy.get('[data-testid="mobile-posts-link"]').should('be.visible');
      cy.get('[data-testid="mobile-topics-link"]').should('be.visible');
      cy.get('[data-testid="mobile-profile-link"]').should('be.visible');
    });
  });

  it('should navigate to topics from the mobile menu', () => {
    cy.intercept('GET', '/api/topics', {
      statusCode: 200,
      body: [],
    }).as('topics');

    loginToPosts();

    cy.get('[data-testid="menu-toggle"]').click();
    cy.get('[data-testid="mobile-topics-link"]').click();

    cy.wait('@topics');
    cy.location('pathname').should('eq', '/topics');
    cy.get('#header-drawer').should('not.exist');
  });
});
