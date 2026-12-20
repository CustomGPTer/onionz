# Parallel crawling — 0.2.0-beta1

The earlier crawler waited for every URL before beginning the next. It now reserves and dispatches up to four page jobs simultaneously, with a user setting from one to six. Jobs from different onion services can proceed independently; page parsing/indexing is serialized for memory safety. HTTP connections and robots-policy lookups are reused within the run. Offline robots failures are cached to avoid repeated waits.

Privacy: all transports still have an explicit loopback Tor SOCKS proxy, disabled local DNS, onion-only URL/redirect validation, no cookies, default TLS certificate validation and no telemetry. No normal-web fallback is introduced. Tor's own infrastructure connections are unchanged.

Service courtesy: a shared host limiter covers the base onion service plus subdomains, holds one request until the response closes, and retains robots/minimum delays. Redirects release the current service lock before following the next destination. Robots-policy lookup occurs before a page takes a host lock. These rules prevent deadlocks and simultaneous requests to the same service.

State: the single coordinator reserves budget for in-flight tasks and claims URLs atomically via Store. Cancel stops all tracked calls and worker waits, joins the pool, then conditionally requeues still-active claims without resetting completed ones. Storage limit stops scheduling and preserves unfinished tasks. New runs cannot start until the previous run drains. Lowering parallelism stops additional scheduling until active work falls below the new limit; existing requests finish normally.

There is no database schema/key migration. New preference parallelism defaults to 4. Activity reports claimed page workers and actual HTTP requests separately. A single-site queue may still show one worker. The settings range does not guarantee 4x/6x speed: Tor, remote servers and crawl delays set practical limits.

Tests: tests/ParallelTest.java (42 checks), tests/queue_claim_test.py (3 checks), current URL/SOCKS tests, startup/FTS regressions and 45 mocked-bridge UI checks. These are host tests, not a physical Android or real-Tor benchmark.
