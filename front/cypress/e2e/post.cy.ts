import { posts } from '../fake_data/posts';
import { topics } from '../fake_data/topics';

const post = posts[0];

const loginToPosts = () => {
  cy.intercept('POST', '/api/auth/login', {
    statusCode: 200,
    body: { token: 'token' },
  }).as('login');
  cy.intercept('GET', '/api/posts/feed', {
    statusCode: 200,
    body: posts,
  }).as('feed');

  cy.login();
  cy.wait('@login');
  cy.wait('@feed');
};

describe('post e2e', () => {
  it('should be able to create new post', () => {
    cy.intercept('GET', '/api/topics', {
      statusCode: 200,
      body: topics,
    });

    cy.intercept('POST', '/api/posts', { statusCode: 200 }).as('createPost');

    loginToPosts();
    cy.url().should('contains', '/posts');

    cy.get('[data-testid="create-post-btn"]').click();
    cy.url().should('contains', '/posts/create');

    cy.get('select#topic').select('3');
    cy.get('input#title').type(post.title);
    cy.get('textarea#content').type(post.content);

    cy.get('button[type="submit"]').click();

    cy.wait('@createPost').then(({ request, response }) => {
      expect(request.body).to.have.property('topic_id', 3);
      expect(request.body).to.have.property('title', 'Post 2');
      expect(request.body).to.have.property('content', 'Content 2');
      expect(response?.statusCode).to.eq(200);
    });

    cy.url().should('match', /\/posts$/);
  });

  it('should display required errors when creating a post without fields', () => {
    cy.intercept('GET', '/api/topics', {
      statusCode: 200,
      body: topics,
    });

    loginToPosts();
    cy.get('[data-testid="create-post-btn"]').click();

    cy.get('select#topic').focus().blur();
    cy.get('input#title').focus().blur();
    cy.get('textarea#content').focus().blur();

    cy.get('#topic-errors').should('contain.text', 'Le thème est obligatoire');
    cy.get('#title-errors').should('contain.text', 'Le titre est obligatoire');
    cy.get('#content-errors').should('contain.text', 'Le contenu est obligatoire');
    cy.get('button[type="submit"]').should('be.disabled');
  });

  it('should be able to see a post details', () => {
    cy.intercept('GET', '/api/posts/2', {
      statusCode: 200,
      body: post,
    }).as('postDetails');

    cy.intercept('GET', '/api/posts/2/comments', {
      statusCode: 200,
      body: [],
    });

    loginToPosts();
    cy.get('[data-testid="post-title-link"]').click();

    cy.wait('@postDetails');
    cy.location('pathname').should('eq', '/posts/2/details');
    cy.get('[data-testid="post-title"]').should('contain.text', post.title);
    cy.get('[data-testid="post-content"]').should('contain.text', post.content);
  });

  it('should be able to comment a post', () => {
    const comment = {
      username: 'test',
      content: 'Excellent commentaire',
    };

    cy.intercept('GET', '/api/posts/2', {
      statusCode: 200,
      body: post,
    });
    cy.intercept('GET', '/api/posts/2/comments', {
      statusCode: 200,
      body: [],
    });
    cy.intercept('POST', '/api/posts/2/comments', {
      statusCode: 200,
      body: comment,
    }).as('createComment');

    loginToPosts();
    cy.get('[data-testid="post-title-link"]').click();

    cy.get('#comment').type(comment.content);
    cy.get('#send-comment').click();

    cy.wait('@createComment').then(({ request, response }) => {
      expect(request.body).to.deep.equal({ content: comment.content });
      expect(response?.statusCode).to.eq(200);
    });
    cy.get('[data-testid="comment-content"]')
      .should('be.visible')
      .and('have.text', comment.content);
  });
});
