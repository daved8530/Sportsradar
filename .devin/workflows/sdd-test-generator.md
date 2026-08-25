---
description: Automatically generate missing unit and acceptance tests based on the Solution Design Document (SDD)
---

# Skill: SDD-Driven Test Generator

## Name
sdd-test-generator

## Purpose
Automatically generate missing unit and acceptance tests based on the Solution Design Document (SDD).
This skill enforces Spec‑Driven Development by ensuring the test suite fully matches the SDD’s testing strategy.

## Inputs
- sddPath: Path to the Solution Design Document (SDD)
- codebasePath: Root directory of the Java project
- testsPath: Directory where tests should be created or updated

## Outputs
A structured report including:
- List of required tests extracted from the SDD
- List of existing tests found in the codebase
- List of missing tests
- Auto-generated test files for missing cases
- Suggested improvements for incomplete tests

## Behavior

### 1. Parse the SDD
Extract the following testing requirements:
- Unit tests for each core operation:
  startMatch
  updateScore
  finishMatch
  getSummary
- Acceptance test reproducing the example scenario
- Edge-case tests:
  invalid scores
  duplicate matches
  missing matches
  case-sensitive team names
- Ordering logic tests:
  total score descending
  startSequence descending
- Additional feature tests:
  event log creation
  event log ordering
  event log immutability
  event log retention (if specified)

Normalize these into a list of required test cases.

### 2. Scan the Test Directory
Check for existing tests:
- Identify test classes (ScoreboardTest, MatchTest, EventLogTest)
- Identify test methods
- Map each test method to an SDD requirement
- Detect missing tests
- Detect incomplete tests (missing assertions)

### 3. Generate Missing Tests
For each missing test, generate:

Test class (if missing)
Example:
ScoreboardSummaryTest.java
EventLogTest.java

Test method
Example:
@Test
void summaryOrdersByTotalScoreDescending() { ... }

Assertions based on SDD rules:
- totalScore ordering
- startSequence ordering
- immutability
- event log correctness
- exception throwing

Setup code:
Create matches using the scoreboard API.

Comments referencing SDD sections:
Example:
// SDD §7: Ordering Logic — total score descending, then startSequence descending

Generated tests must be:
- deterministic
- isolated
- readable
- aligned with the SDD
- using JUnit 5

### 4. Update Existing Tests (Optional)
If a test exists but is incomplete:
- Add missing assertions
- Add missing setup
- Add missing negative cases
- Add comments referencing SDD

### 5. Produce a Test Coverage Report
Example output:

SDD Test Coverage Report — 78%

✔ startMatch tests present
✔ updateScore tests present
✔ finishMatch tests present
✔ summary ordering tests present

⚠ Missing test: negative score validation
⚠ Missing test: duplicate team name case sensitivity

❌ Missing test: event log immutability
❌ Missing acceptance test: example scenario

Generated 4 new test files.
Updated 2 existing test files.

## Notes
This skill is the second step in your Spec‑Driven Development workflow.
Run it after implementing features and after running the SDD Reviewer.
