import { topics } from '../fake_data/topics';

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

describe('topic e2e', () => {
  it('should be able to subscribe to a topic', () => {
    cy.intercept('GET', '/api/topics', {
      statusCode: 200,
      body: topics,
    });
    cy.intercept('POST', '/api/topics/3/subscribe', {
      statusCode: 200,
      body: { message: 'Subscribed' },
    }).as('subscribe');

    loginToPosts();
    cy.visit('/topics');

    cy.get('[data-testid="topic-item-3"] [data-testid="topic-action"]').click();
    cy.wait('@subscribe').then(({ request, response }) => {
      expect(request.url).to.include('/api/topics/3/subscribe');
      expect(response?.statusCode).to.eq(200);
    });
    cy.get('[data-testid="topic-item-3"] [data-testid="topic-action"]').should('be.disabled');
  });

  it('should be able to unsubscribe from a topic', () => {
    let subscribedRequests = 0;

    cy.intercept('GET', '/api/user', {
      statusCode: 200,
      body: {
        username: 'test',
        email: 'test@email.fr',
      },
    });
    cy.intercept('GET', '/api/topics/subscribed', (request) => {
      subscribedRequests += 1;
      request.reply({
        statusCode: 200,
        body: subscribedRequests === 1 ? topics : [],
      });
    }).as('subscribedTopics');
    cy.intercept('DELETE', '/api/topics/3/subscribe', {
      statusCode: 200,
      body: { message: 'Unsubscribed' },
    }).as('unsubscribe');

    loginToPosts();
    cy.visit('/profile');
    cy.wait('@subscribedTopics');

    cy.get('[data-testid="topic-item-3"] [data-testid="topic-action"]').click();
    cy.wait('@unsubscribe').then(({ request, response }) => {
      expect(request.url).to.include('/api/topics/3/subscribe');
      expect(response?.statusCode).to.eq(200);
    });
    cy.wait('@subscribedTopics');
    cy.get('[data-testid="topic-item-3"]').should('not.exist');
    cy.location('pathname').should('eq', '/profile');
  });
});
