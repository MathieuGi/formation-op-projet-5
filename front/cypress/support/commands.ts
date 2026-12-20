/// <reference types="cypress" />

declare namespace Cypress {
  interface Chainable<Subject = any> {
    login(withUsername?: boolean): Chainable<string>;
  }
}

const credentials: { username: string; email: string; password: string } = {
  username: 'test',
  email: 'test@email.fr',
  password: 'Azer12!!',
};

Cypress.Commands.add('login', (withUsername?: boolean) => {
  const { username, email, password } = credentials;
  cy.visit('http://localhost:4200');

  cy.get('[data-testid="login"]').click();

  cy.get('input[id=identifier]').type(withUsername ? username : email);
  cy.get('input[id=password]').type(password, { log: false });
  cy.get('button[type="submit"]').click();
});

// ***********************************************
// This example commands.ts shows you how to
// create various custom commands and overwrite
// existing commands.
//
// For more comprehensive examples of custom
// commands please read more here:
// https://on.cypress.io/custom-commands
// ***********************************************
//
//
// -- This is a parent command --
// Cypress.Commands.add('login', (email, password) => { ... })
//
//
// -- This is a child command --
// Cypress.Commands.add('drag', { prevSubject: 'element'}, (subject, options) => { ... })
//
//
// -- This is a dual command --
// Cypress.Commands.add('dismiss', { prevSubject: 'optional'}, (subject, options) => { ... })
//
//
// -- This will overwrite an existing command --
// Cypress.Commands.overwrite('visit', (originalFn, url, options) => { ... })
//
// declare global {
//   namespace Cypress {
//     interface Chainable {
//       login(email: string, password: string): Chainable<void>
//       drag(subject: string, options?: Partial<TypeOptions>): Chainable<Element>
//       dismiss(subject: string, options?: Partial<TypeOptions>): Chainable<Element>
//       visit(originalFn: CommandOriginalFn, url: string, options: Partial<VisitOptions>): Chainable<Element>
//     }
//   }
// }
