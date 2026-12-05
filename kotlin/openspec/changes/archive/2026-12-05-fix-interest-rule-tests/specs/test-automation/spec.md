# Spec Delta

## ADDED Requirements

### Requirement: Interest rules are covered by acceptance scenarios
The Cucumber acceptance scenarios SHALL cover every user-facing interest behavior — each
plan type's interest rule, including the new supersonic and divine plans — with literal
expected balances.

#### Scenario: New plan types have acceptance scenarios
- **WHEN** the acceptance suite runs
- **THEN** the supersonic and divine plan scenarios are executed alongside the basic,
  student, and premium scenarios

#### Scenario: Scenarios assert literal expected values
- **WHEN** an interest scenario runs
- **THEN** it asserts the documented literal balance for its plan type and age without
  re-implementing the calculation
