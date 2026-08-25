---
description: Validate that the current codebase fully complies with the Solution Design Document (SDD)
---

# Skill: SDD Compliance Reviewer

## Name
sdd-reviewer

## Purpose
Validate that the current codebase fully complies with the Solution Design Document (SDD).
This skill enforces Spec‑Driven Development by treating the SDD as the authoritative contract.

## Inputs
- sddPath: Path to the Solution Design Document (SDD)
- codebasePath: Root directory of the Java project
- testsPath (optional): Directory containing test files

## Outputs
A structured compliance report including:
- PASS / FAIL for each SDD requirement
- Missing validations
- Missing tests
- Incorrect sorting logic
- Violations of immutability
- Violations of encapsulation
- Missing domain rules
- Suggested fixes

## Behavior

### 1. Parse the SDD
Extract and normalize the following sections:
- Data Model
- Core Operations
- Additional Operation
- Ordering Logic
- Edge Cases
- Trade-offs
- Testing Strategy

These become the "contract" for validation.

### 2. Scan the Codebase

#### 2.1 Package Structure
Verify presence of:
com.sportradar.scoreboard

#### 2.2 Domain Entity: Match
Check that:
- Match is immutable
- implemented as a record or class with final fields
- no setters
- no public mutation
- fields match SDD:
  homeTeam
  awayTeam
  homeScore
  awayScore
  startSequence

#### 2.3 Scoreboard API
Verify the following public operations exist:
- startMatch
- updateScore
- finishMatch
- getSummary
- exactly one additional operation (must be getMatchEvents)

#### 2.4 Validation Rules
Check that:
- scores are non-negative
- teams cannot play two matches simultaneously
- match must exist before update/finish
- MatchNotFoundException is thrown where appropriate

#### 2.5 Ordering Logic
Verify sorting is:
1. total score descending
2. startSequence descending

#### 2.6 Additional Feature: Event Log
Check that:
- event log exists
- events append on start/update/finish
- events are immutable
- events are chronological
- getMatchEvents returns unmodifiable list

#### 2.7 Edge Cases
Verify:
- team names are case-sensitive
- no persistence
- monotonic startSequence
- single-threaded assumption documented

### 3. Scan Tests
Check for tests covering:
- startMatch
- updateScore
- finishMatch
- getSummary ordering
- example scenario
- negative scores
- duplicate team names
- missing matches
- event log behavior

### 4. Generate Compliance Report
Example output:

SDD Compliance Report — PASS (92%)

✔ Match is immutable
✔ Scoreboard API matches spec
✔ startSequence monotonic
✔ Sorting logic correct
✔ Event log implemented
✔ Exceptions correct
✔ Validation rules correct

⚠ Missing test: event log retention
⚠ Missing test: duplicate team name case sensitivity

❌ Issue: updateScore does not validate negative scores
❌ Issue: getSummary does not use reversed ordering for startSequence

### 5. Suggest Fixes
For each FAIL or WARNING, provide:
- exact code changes
- missing tests
- missing validations
- missing documentation

## Notes
This skill is the foundation of your Spec‑Driven Development workflow.
Run it after every feature implementation to ensure full compliance with the SDD.