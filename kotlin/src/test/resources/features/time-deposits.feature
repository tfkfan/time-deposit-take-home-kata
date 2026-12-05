Feature: Time deposit API

  The API exposes two endpoints: retrieve all time deposits, and update their
  balances for an optional as-of date (defaults to today). Interest is one month
  of the annual plan rate, rounded half-up to two decimal places.

  These scenarios run against a running dev cluster (see deploy-cluster.sh) and
  assert literal expected values without re-implementing the calculation.

  Scenario: Retrieve all time deposits with their withdrawals
    Given a time deposit with id 1, plan "basic", balance 1234567.0 opened on "2024-01-01"
    And a time deposit with id 2, plan "student", balance 50000.0 opened on "2024-03-01"
    And a withdrawal with id 1, amount 250.0 on "2024-06-30" for deposit 2
    When I retrieve all time deposits
    Then the response contains 2 deposits
    And deposit 1 has balance 1234567.0
    And deposit 1 has no withdrawals
    And deposit 2 has balance 50000.0
    And deposit 2 has 1 withdrawals
    And deposit 2 has a withdrawal of amount 250.0 on "2024-06-30"

  Scenario: A basic plan earns 1% monthly interest once older than 30 days
    Given a time deposit with id 1, plan "basic", balance 1234567.0 opened on "2024-01-01"
    When I update balances as of "2024-02-15"
    Then deposit 1 has balance 1235595.81
    And deposit 1 last interest applied date is "2024-02-15"

  Scenario: A student plan earns 3% monthly interest while 31 to 365 days old
    Given a time deposit with id 1, plan "student", balance 50000.0 opened on "2024-01-01"
    When I update balances as of "2024-02-15"
    Then deposit 1 has balance 50125.0
    And deposit 1 last interest applied date is "2024-02-15"

  Scenario: No plan earns interest within the first 30 days
    Given a time deposit with id 1, plan "basic", balance 1000.0 opened on "2024-01-15"
    When I update balances as of "2024-02-14"
    Then deposit 1 has balance 1000.0
    And deposit 1 last interest applied date is empty

  Scenario: A premium plan earns nothing until older than 45 days
    Given a time deposit with id 1, plan "premium", balance 250000.0 opened on "2024-01-01"
    When I update balances as of "2024-02-15"
    Then deposit 1 has balance 250000.0
    And deposit 1 last interest applied date is empty

  Scenario: A premium plan earns 5% monthly interest once older than 45 days
    Given a time deposit with id 1, plan "premium", balance 250000.0 opened on "2024-01-01"
    When I update balances as of "2024-02-16"
    Then deposit 1 has balance 251041.67
    And deposit 1 last interest applied date is "2024-02-16"

  Scenario: An unknown plan type earns nothing
    Given a time deposit with id 1, plan "gold", balance 100000.0 opened on "2024-01-01"
    When I update balances as of "2024-06-01"
    Then deposit 1 has balance 100000.0
    And deposit 1 last interest applied date is empty

  Scenario: A supersonic plan earns 7% monthly interest once older than 60 days
    Given a time deposit with id 1, plan "supersonic", balance 100000.0 opened on "2024-01-01"
    When I update balances as of "2024-03-15"
    Then deposit 1 has balance 100583.33
    And deposit 1 last interest applied date is "2024-03-15"

  Scenario: A divine plan earns 10% monthly interest once older than 90 days
    Given a time deposit with id 1, plan "divine", balance 100000.0 opened on "2024-01-01"
    When I update balances as of "2024-04-15"
    Then deposit 1 has balance 100833.33
    And deposit 1 last interest applied date is "2024-04-15"

  Scenario: A repeated update for the same date does not re-apply interest
    Given a time deposit with id 1, plan "basic", balance 1234567.0 opened on "2024-01-01"
    When I update balances as of "2024-02-15"
    And I update balances as of "2024-02-15"
    Then deposit 1 has balance 1235595.81
    And deposit 1 last interest applied date is "2024-02-15"

  Scenario: Updating balances without a date defaults to today
    Given a time deposit with id 1, plan "basic", balance 100000.0 opened on "2000-01-01"
    When I update balances without a date
    Then deposit 1 balance is greater than 100000.0
    And deposit 1 last interest applied date is today
