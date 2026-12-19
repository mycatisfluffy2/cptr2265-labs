# Final — Quality Service Level Objectives (SLOs)

Adapted from Lab 15's original SLO document, which described a unit converter. These targets apply to the Notes & Logs calculator API. They are intended objectives, not measured service performance or an implemented alerting system.

## 1. Availability SLO

- **Objective:** Maintain 99.5% application availability over a rolling 30-day period for a persistent deployment.
- **Measurement:** Sample `GET /health` each minute; HTTP 200 means both service and database are reachable.
- **Alert threshold:** Availability below 99.5% over the measurement period.

The temporary staging runner verifies health during each deployment. It cannot establish 30-day uptime.

## 2. Performance SLO

- **Objective:** At least 95% of valid API calculation requests complete within 200 milliseconds.
- **Measurement:** Calculate the 95th percentile from structured `latency_ms` values for `/calculate`, or from client-side timings.
- **Alert threshold:** 95th percentile above 200 milliseconds over five minutes.

Lab 4's separate desktop target is 99% of valid calculations in under 0.4 seconds, with history updated within one second. Neither target has been measured by the automated suite.

## 3. Error rate SLO

- **Objective:** Fewer than 1% of valid calculation requests fail.
- **Measurement:** Count HTTP server errors and otherwise valid calculations returning `storage: not-saved`; divide by valid requests.
- **Alert threshold:** Error rate at or above 1% over five minutes.

Correctly rejected invalid input is not an application failure. The structured logs include status and latency; a monitoring system would also need to track storage errors and implement these alerts.

## Monitoring strategy

Lab 15 structured logging and Docker health checks remain implemented. CI captures health and integration outputs, Compose status and logs. Continuous metrics collection, 30-day availability measurements, log retention policies and alerting are future work.
