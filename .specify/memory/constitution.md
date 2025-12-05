<!--
================================================================================
SYNC IMPACT REPORT
================================================================================
Version change: 1.0.0 → 1.1.0 (MINOR - new rule added)
Modified principles: None
Added sections:
  - New rule in "Architecture & Design Constraints": Documentation Language Requirements
Removed sections: None
Templates requiring updates:
  - .specify/templates/plan-template.md: ⚠ Manual review recommended (output should be zh-TW)
  - .specify/templates/spec-template.md: ⚠ Manual review recommended (output should be zh-TW)
  - .specify/templates/tasks-template.md: ⚠ Manual review recommended (output should be zh-TW)
  - .specify/templates/checklist-template.md: ⚠ Manual review recommended (output should be zh-TW)
  - .specify/templates/agent-file-template.md: ✅ No updates required (developer-facing)
Follow-up TODOs:
  - Templates are structural (English placeholders). Generated output from commands MUST be zh-TW.
================================================================================
-->

# Saga-Camunda Constitution

## Core Principles

### I. Code Quality Excellence

All code MUST meet the following non-negotiable quality standards:

- **Readability**: Code MUST be self-documenting with clear naming conventions; comments are reserved for explaining "why", not "what"
- **Maintainability**: Functions MUST have a single responsibility and be no longer than 30 lines; classes MUST be cohesive and focused
- **Consistency**: All code MUST follow established project style guides and formatting rules enforced by automated tooling
- **No Magic**: Avoid magic numbers, magic strings, and implicit behavior; all configuration MUST be explicit and documented
- **Clean Code**: No dead code, no commented-out code, no TODO comments in production code; technical debt MUST be tracked in issues

**Rationale**: High code quality reduces maintenance burden, accelerates onboarding, and prevents defects from reaching production.

### II. Test-First Development (NON-NEGOTIABLE)

Testing is mandatory and MUST follow Test-Driven Development practices:

- **Red-Green-Refactor**: Tests MUST be written first, verified to fail, then implementation written to pass
- **Test Coverage**: Minimum 80% code coverage for all new code; critical paths MUST have 100% coverage
- **Test Types Required**:
  - Unit tests for all business logic
  - Integration tests for all external system interactions
  - Contract tests for all API boundaries
- **Test Independence**: Each test MUST be independent and repeatable; no shared mutable state between tests
- **Meaningful Assertions**: Tests MUST verify behavior, not implementation; avoid testing private methods directly

**Rationale**: Test-first development ensures correctness, enables safe refactoring, and serves as living documentation of expected behavior.

### III. Behavior-Driven Development (BDD)

All features MUST be specified and validated using BDD practices:

- **Gherkin Syntax**: User scenarios MUST be written using Given-When-Then format
- **Ubiquitous Language**: Scenarios MUST use domain terminology that both technical and non-technical stakeholders understand
- **Executable Specifications**: BDD scenarios MUST be automated and run as part of the test suite
- **Single Behavior Per Scenario**: Each scenario MUST test exactly one behavior; avoid scenario outlines that obscure intent
- **Business Value Focus**: Scenarios MUST describe business outcomes, not technical implementation details

**Rationale**: BDD bridges the gap between requirements and implementation, ensuring the system delivers actual business value and stakeholders can validate behavior.

### IV. Domain-Driven Design (DDD)

The codebase MUST follow Domain-Driven Design principles:

- **Ubiquitous Language**: All code entities, methods, and variables MUST use terminology from the business domain
- **Bounded Contexts**: System MUST be divided into clearly defined bounded contexts with explicit boundaries
- **Aggregates**: Related entities MUST be grouped into aggregates with a single aggregate root controlling all access
- **Domain Events**: Significant state changes MUST publish domain events for cross-context communication
- **Anti-Corruption Layer**: Integration with external systems MUST use an anti-corruption layer to protect domain integrity
- **Rich Domain Model**: Business logic MUST live in domain entities, not in services; avoid anemic domain models

**Rationale**: DDD ensures the software model accurately reflects the business domain, making the system easier to understand, modify, and extend.

### V. SOLID Principles (NON-NEGOTIABLE)

All object-oriented code MUST adhere to SOLID principles:

- **Single Responsibility (S)**: Each class MUST have exactly one reason to change; extract classes when responsibilities diverge
- **Open/Closed (O)**: Classes MUST be open for extension but closed for modification; use abstractions and composition
- **Liskov Substitution (L)**: Subtypes MUST be substitutable for their base types without altering program correctness
- **Interface Segregation (I)**: Clients MUST NOT be forced to depend on interfaces they do not use; prefer small, focused interfaces
- **Dependency Inversion (D)**: High-level modules MUST NOT depend on low-level modules; both MUST depend on abstractions

**Rationale**: SOLID principles create flexible, maintainable code that can evolve with changing requirements while minimizing the risk of regressions.

### VI. Framework Isolation (Infrastructure Layer Only)

Frameworks and external libraries MUST be confined to the infrastructure layer:

- **Clean Architecture**: The system MUST follow clean architecture with domain at the center, independent of frameworks
- **Framework Independence**: Domain and application layers MUST NOT import or depend on framework-specific code
- **Adapters Pattern**: All framework interactions MUST occur through adapters in the infrastructure layer
- **Port/Adapter Boundary**: Use ports (interfaces) in the domain layer and adapters (implementations) in the infrastructure layer
- **Testability**: Domain logic MUST be testable without starting any framework, container, or external service
- **Migration Ready**: Switching frameworks MUST only require changes to the infrastructure layer

**Rationale**: Framework isolation protects business logic from framework churn, enables pure unit testing, and allows technology choices to evolve independently.

### VII. User Experience Consistency

All user-facing interfaces MUST deliver consistent, predictable experiences:

- **Design System**: All UI components MUST follow the established design system and component library
- **Interaction Patterns**: Similar actions MUST behave consistently across all screens and contexts
- **Error Handling**: All errors MUST be presented in user-friendly language with clear recovery actions
- **Response Feedback**: All user actions MUST provide immediate feedback (loading states, success/error confirmations)
- **Accessibility**: All interfaces MUST meet WCAG 2.1 AA compliance standards
- **Responsive Design**: All interfaces MUST function correctly across supported device sizes and orientations

**Rationale**: Consistent UX reduces user friction, builds trust, lowers support burden, and ensures accessibility for all users.

### VIII. Performance Requirements

All system components MUST meet defined performance standards:

- **Response Time**: API endpoints MUST respond within 200ms at p95 under normal load
- **Throughput**: System MUST handle defined peak load without degradation (documented per service)
- **Resource Efficiency**: Memory and CPU usage MUST stay within defined limits; no memory leaks permitted
- **Database Performance**: All queries MUST be optimized with proper indexing; no N+1 query patterns allowed
- **Caching Strategy**: Frequently accessed, rarely changed data MUST be cached appropriately
- **Performance Testing**: All critical paths MUST have automated performance tests in the CI/CD pipeline
- **Monitoring**: All services MUST expose metrics for latency, throughput, and error rates

**Rationale**: Performance directly impacts user experience, operational costs, and system reliability. Proactive performance management prevents costly remediation.

## Architecture & Design Constraints

The following architectural constraints MUST be observed:

- **Layered Architecture**: Application MUST be organized into Domain, Application, Infrastructure, and Presentation layers
- **Dependency Direction**: Dependencies MUST flow inward (Infrastructure → Application → Domain); never outward
- **No Circular Dependencies**: Circular dependencies between modules, packages, or classes are forbidden
- **Configuration Externalization**: All environment-specific configuration MUST be externalized (environment variables, config files)
- **Secrets Management**: Credentials and secrets MUST NEVER be committed to version control; use approved secrets management
- **API Design**: All APIs MUST follow RESTful conventions (or GraphQL spec if applicable) with proper versioning
- **Database Migrations**: All schema changes MUST be managed through versioned, reversible migrations

### Documentation Language Requirements

- **Constitution Language**: This constitution document MUST remain in English
- **Project Documentation Language**: All specifications (spec.md), implementation plans (plan.md), and user-facing documentation MUST be written in Traditional Chinese (zh-TW)
- **Code Comments**: Code comments and inline documentation MAY be in English for technical clarity
- **API Documentation**: Public API documentation intended for end-users MUST be in Traditional Chinese (zh-TW)
- **Internal Technical Docs**: Internal technical documentation (architecture decisions, developer guides) MAY be in English

**Rationale**: Traditional Chinese documentation ensures accessibility for the primary stakeholder audience while maintaining English for governance artifacts that require precise technical language.

## Quality Gates

All changes MUST pass the following gates before merging:

- **Automated Tests**: All tests MUST pass (unit, integration, contract, performance)
- **Code Coverage**: Coverage MUST NOT decrease; new code MUST meet minimum thresholds
- **Static Analysis**: No new warnings from linters, type checkers, or security scanners
- **Code Review**: At least one approved review from a qualified team member
- **Documentation**: Public APIs and significant behaviors MUST be documented
- **Performance Baseline**: No performance regressions beyond defined tolerance (5%)

## Governance

This constitution supersedes all other development practices and guidelines. All decisions MUST be traceable to these principles.

### Amendment Process

1. Proposed amendments MUST be documented with rationale and impact assessment
2. Amendments require review and approval from project technical leadership
3. Approved amendments MUST include a migration plan for existing code if applicable
4. All amendments MUST be versioned according to semantic versioning:
   - MAJOR: Backward-incompatible changes to principles or their removal
   - MINOR: New principles, sections, or material expansions
   - PATCH: Clarifications, typo fixes, non-semantic refinements

### Compliance

- All pull requests MUST verify compliance with these principles
- Code reviews MUST include a constitution compliance check
- Complexity or deviations MUST be documented and justified in the implementation plan
- Periodic audits SHOULD be conducted to ensure ongoing compliance

**Version**: 1.1.0 | **Ratified**: 2025-12-04 | **Last Amended**: 2025-12-04
