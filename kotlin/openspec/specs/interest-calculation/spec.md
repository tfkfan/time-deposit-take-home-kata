# interest-calculation Specification

## Purpose

Defines how the service applies time-deposit interest: through two cooperating engines — a
legacy engine that preserves the documented basic/student/premium behavior, and an
externalized Drools rule engine that owns the new plan types — with deposits routed between
them by plan type and age, while the documented legacy results stay unchanged.

## Requirements

### Requirement: Deposits are routed to the legacy or rule engine by plan type
The system SHALL apply interest to a deposit with exactly one engine: a basic, student, or
premium deposit that meets its legacy age threshold uses the legacy engine; every other
deposit uses the rule engine.

#### Scenario: Legacy plan types use the legacy engine
- **WHEN** a basic, student, or premium deposit that meets its legacy age threshold is updated
- **THEN** its balance and last interest applied date match the documented plan interest rules

#### Scenario: Other plan types use the rule engine
- **WHEN** a deposit whose plan type is not basic/student/premium (or whose legacy threshold is not met) is updated
- **THEN** its balance and last interest applied date are determined by the external rule resources

### Requirement: Interest rules are externalized
The system SHALL define the new plan interest rates and age thresholds in external rule
resources that operators can edit without recompiling application code.

#### Scenario: Rule resources are external
- **WHEN** an operator edits a new plan's rate or age threshold in the external rule resources
- **THEN** the rule engine applies the edited value without any change to application code

### Requirement: New plan types earn interest via the rule engine
The rule engine SHALL apply the externalized rate and age threshold for each new plan type,
with half-up rounding to two decimal places.

#### Scenario: Supersonic plan earns one month of 7% after 60 days
- **WHEN** a `supersonic` deposit of 100000.00 opened on 2024-01-01 is updated as of 2024-03-15
- **THEN** its balance becomes 100583.33 and its last interest applied date is 2024-03-15

#### Scenario: Divine plan earns one month of 10% after 90 days
- **WHEN** a `divine` deposit of 100000.00 opened on 2024-01-01 is updated as of 2024-04-15
- **THEN** its balance becomes 100833.33 and its last interest applied date is 2024-04-15

#### Scenario: Unknown plan type earns nothing
- **WHEN** a deposit with an unknown plan type is updated
- **THEN** its balance remains unchanged and its last interest applied date stays empty
