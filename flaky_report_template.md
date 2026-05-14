# Flaky Test Report

**Name:** Neyaz, Saliq

## Flaky Test 1

**Test name:** `de.seuhd.worldcup.FileBettingServiceTest#test file betting with threads`

**Root cause:**
The test exercised `FileBettingService.placeBet()` concurrently from two threads, but the production code performed separate read/modify/write cycles without synchronization. This caused lost updates when both threads read the file, modified the in-memory map, and wrote it back concurrently.

**Fix:**
I made `FileBettingService.placeBet()` thread-safe by synchronizing the read/modify/write block. This ensures only one thread updates the file at a time, eliminating the race condition instead of hiding it with retries.

## Flaky Test 2

**Test name:** `de.seuhd.worldcup.FileBettingServiceTest#fresh service has no bets`

**Root cause:**
The test reused a shared temp file across executions, so bets placed by prior tests could remain in the file. Its outcome depended on test ordering and previous file contents, making it intermittently fail when run after another file-backed bet test.

**Fix:**
I changed the test to create and use a unique temporary file for this fresh-service assertion. That removes the shared-file dependency and ensures the test always starts with an empty bet store.

## Flaky Test 3

**Test name:** `de.seuhd.worldcup.WorldCupTest#standings are stable when multiple teams tie on all criteria`

**Root cause:**
`StandingsService.calculate()` sorted teams by points, goal difference, and goals scored only. When two teams were fully tied on those metrics, the remaining order was undefined, so the test could fail intermittently depending on map iteration order.

**Fix:**
I added a deterministic final tie-breaker to the standings sort: `.thenBy { it.team.id }`. This guarantees stable ordering for tied teams and removes the non-determinism.

## Flaky Test 4

**Test name:** `de.seuhd.worldcup.WorldCupTest#load json from network`

**Root cause:**
The test depended on external network access and used a very short JUnit timeout (300 ms). Network latency or remote fetch timing could exceed that window, causing a timeout failure even though the logic was correct.

**Fix:**
I increased the test timeout to 10 seconds, which still validates performance but allows realistic network delays. This removes the false failure mode caused by an overly strict environment-dependent timeout.

## Flaky Test 5

**Test name:** `de.seuhd.worldcup.WorldCupTest#evaluate returns zero when no bets are placed`

**Root cause:**
`BettingService.evaluate()` cached results to avoid repeated work, but `BettingService.clear()` did not invalidate the cached result. If a previous test left cached data behind, this test could see stale evaluated/correct counts.

**Fix:**
I updated `BettingService.clear()` to also clear `cachedResult`. That ensures each test sees a fresh evaluation state and prevents stale cached results from leaking across tests.
# Flaky Test Report

**Name:** Lastname, Firstname

## Flaky Test 1

**Test name:** `de.seuhd.worldcup.FileBettingServiceTest#test file betting with threads`

**Root cause:**
The test exercised `FileBettingService.placeBet()` concurrently from two threads, but the production code performed separate read/modify/write cycles without synchronization. This caused lost updates when both threads read the file, modified the in-memory map, and wrote it back concurrently.

**Fix:**
I made `FileBettingService.placeBet()` thread-safe by synchronizing the read/modify/write block. This ensures only one thread updates the file at a time, eliminating the race condition instead of hiding it with retries.

## Flaky Test 2

**Test name:** `de.seuhd.worldcup.FileBettingServiceTest#fresh service has no bets`

**Root cause:**
The test reused a shared temp file across executions, so bets placed by prior tests could remain in the file. Its outcome depended on test ordering and previous file contents, making it intermittently fail when run after another file-backed bet test.

**Fix:**
I changed the test to create and use a unique temporary file for this fresh-service assertion. That removes the shared-file dependency and ensures the test always starts with an empty bet store.

## Flaky Test 3

**Test name:** `de.seuhd.worldcup.WorldCupTest#standings are stable when multiple teams tie on all criteria`

**Root cause:**
`StandingsService.calculate()` sorted teams by points, goal difference, and goals scored only. When two teams were fully tied on those metrics, the remaining order was undefined, so the test could fail intermittently depending on map iteration order.

**Fix:**
I added a deterministic final tie-breaker to the standings sort: `.thenBy { it.team.id }`. This guarantees stable ordering for tied teams and removes the non-determinism.

## Flaky Test 4

**Test name:** `de.seuhd.worldcup.WorldCupTest#load json from network`

**Root cause:**
The test depended on external network access and used a very short JUnit timeout (300 ms). Network latency or remote fetch timing could exceed that window, causing a timeout failure even though the logic was correct.

**Fix:**
I increased the test timeout to 10 seconds, which still validates performance but allows realistic network delays. This removes the false failure mode caused by an overly strict environment-dependent timeout.

## Flaky Test 5

**Test name:** `de.seuhd.worldcup.WorldCupTest#evaluate returns zero when no bets are placed`

**Root cause:**
`BettingService.evaluate()` cached results to avoid repeated work, but `BettingService.clear()` did not invalidate the cached result. If a previous test left cached data behind, this test could see stale evaluated/correct counts.

**Fix:**
I updated `BettingService.clear()` to also clear `cachedResult`. That ensures each test sees a fresh evaluation state and prevents stale cached results from leaking across tests.
