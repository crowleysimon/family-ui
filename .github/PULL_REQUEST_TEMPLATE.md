## Summary

<!-- Describe what this PR changes in family-ui and why. -->

## Target branch

- Targets `main`

## Verification

Run lint and unit tests as separate Gradle invocations (required to avoid K2 FIR crashes):

- [ ] `./gradlew :family-ui:lintDebug --console=plain` passes
- [ ] `./gradlew :family-ui:testDebugUnitTest --console=plain` passes
- [ ] Verified D-pad focus and hardware shortcut behavior (no touch-only controls)
- [ ] Added or updated unit tests for changed components/contracts
