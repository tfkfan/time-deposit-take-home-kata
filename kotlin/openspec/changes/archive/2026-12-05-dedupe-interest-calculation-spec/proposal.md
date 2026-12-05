# Proposal

## Why

The `interest-calculation` capability duplicates behavior that `time-deposits` already owns:
its "Legacy plans keep documented interest behavior" requirement re-states the
basic/student/premium rates already specified by `time-deposits` "Plan interest rules". The
same legacy behavior is therefore specified in two capabilities, blurring the boundary
between product behavior (`time-deposits`) and engine extensibility (`interest-calculation`).

## What Changes

- Remove the duplicated "Legacy plans keep documented interest behavior" requirement from
  `interest-calculation`; legacy plan rates remain owned by `time-deposits`.

## Capabilities

### New Capabilities

<!-- None -->

### Modified Capabilities

- `interest-calculation`: removed the duplicate legacy-rates requirement; no externally
  observable behavior changes.

## Impact

- `openspec/specs/interest-calculation/spec.md` (main spec, updated via delta sync).
