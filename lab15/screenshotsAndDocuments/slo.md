# Lab 15 - Quality Service Level Objectives (SLOs)

## Project Overview

The Capstone project is a web-based Unit Converter that allows users to convert between different units of measurement, including length, weight, volume, temperature, and speed.

The following Service Level Objectives define the expected quality, reliability, and performance of the application.

## 1. Availability SLO

- **Objective:** Maintain 99.5% application availability over a rolling 30-day period.
- **Measurement:** Automated health checks will run every minute to determine whether the application is accessible and responding successfully.
- **Alert Threshold:** An alert will be triggered if availability falls below 99.5% over the measurement period.

This objective ensures that users can reliably access the Unit Converter when needed.

## 2. Performance SLO

- **Objective:** At least 95% of conversion requests should complete within 200 milliseconds.
- **Measurement:** Conversion response times will be recorded using application performance metrics or structured logs. The 95th percentile response time will be calculated from these measurements.
- **Alert Threshold:** An alert will be triggered if the 95th percentile response time exceeds 200 milliseconds over a five-minute period.

This objective ensures that users receive conversion results quickly and have a responsive experience.

## 3. Error Rate SLO

- **Objective:** Less than 1% of valid conversion requests should result in application errors.
- **Measurement:** The number of failed valid conversion requests will be divided by the total number of valid conversion requests and multiplied by 100. Errors will be tracked using structured application logs or monitoring metrics.
- **Alert Threshold:** An alert will be triggered if the error rate reaches or exceeds 1% over a five-minute period.

Invalid user inputs that are handled correctly will not count as application failures.

## Monitoring Strategy

Structured logging, automated health checks, and performance monitoring will be used to evaluate these objectives. Alerts will help identify availability issues, slow response times, and unexpected application errors.

## Conclusion

These Service Level Objectives establish measurable quality expectations for the Unit Converter and will help ensure that the application remains reliable, responsive, and functional.

Because the Capstone project is currently in the planning phase, these objectives represent intended targets rather than measured application performance.