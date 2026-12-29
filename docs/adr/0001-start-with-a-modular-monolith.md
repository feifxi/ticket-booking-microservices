# 1. Start with a modular monolith

**Status:** accepted

## Context

The goal is a set of microservices, but the right boundaries are still a guess. Moving a boundary inside one
codebase is a refactoring. Moving it between services means changing APIs, data and deployments.

## Decision

Build Catalog and Booking as modules of one Spring Boot application. Spring Modulith checks the boundaries in
every build. A module becomes a service only when there is a reason, starting with Payment in stage 2.

## Consequences

- One build, one deployment and local transactions while the domain is still changing.
- Boundaries need discipline: a module may only use the types in another module's top-level package.
- Modules cannot be scaled or deployed on their own yet.
