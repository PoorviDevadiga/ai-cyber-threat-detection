# AI-Powered Cyber Threat Detection System

## Overview

The AI-Powered Cyber Threat Detection System is an end-to-end cybersecurity application designed to detect suspicious authentication activity using a combination of deterministic security rules and machine learning.

The system consists of a secure Spring Boot backend, PostgreSQL database, Python Flask machine-learning service, risk engine, alert management system, and role-protected security dashboard.

The application detects threats such as brute-force login activity by analyzing security events, applying rule-based detection, and using a trained machine-learning model to identify suspicious behavior. The rule engine and ML prediction are combined by the risk engine to determine the final risk level and generate security alerts.

The system also implements authentication, BCrypt password hashing, role-based access control, input validation, rate limiting, graceful degradation when the ML service is unavailable, automated tests, and Docker-based deployment.

## Architecture

```mermaid
flowchart TD
    U[Users] --> SB[Spring Boot Backend]

    SB --> SEC[Spring Security]
    SEC --> RBAC[Authentication & RBAC]

    SB --> SE[Security Events]
    SE --> RE[Rule Engine]
    SE --> ML[Python ML Service]

    RE --> RISK[Risk Engine]
    ML --> RISK

    RISK --> ALERT[Alert Manager]
    ALERT --> DB[(PostgreSQL Database)]

    DB --> DASH[Security Dashboard]
    SB --> DASH

    RE -.->|Deterministic Detection| ALERT
    ML -.->|Threat Prediction| RISK
```
## Tech Stack

### Backend
- Java 17
- Spring Boot 4
- Spring Security
- Spring Data JPA / Hibernate
- Maven

### Database
- PostgreSQL 16
- pgAdmin

### Machine Learning
- Python 3
- Flask
- scikit-learn
- Random Forest
- NumPy
- Joblib

### Frontend
- HTML
- CSS
- JavaScript

### Testing & API Tools
- JUnit
- Mockito
- Spring Boot Test
- Postman
- cURL

### Deployment
- Docker
- Docker Compose

## How to Run

### Option 1: Docker Compose

Make sure Docker Desktop is running.

From the project root directory:

```bash
docker compose up --build
```
This starts:

- PostgreSQL database
- Python Flask ML service
- Spring Boot backend

The main application will be available at:

- Backend: `http://localhost:8080`
- ML service: `http://localhost:5000`
- Dashboard: `http://localhost:8080/dashboard.html`

To stop the containers:

```bash
docker compose down
```
To stop the containers and remove the PostgreSQL volume:

```bash
docker compose down -v
```
### Option 2: Manual Setup

#### 1. Start PostgreSQL

Create the `threat_detection` database and make sure PostgreSQL is running.

#### 2. Start the ML Service

Open the `threat-detection-ml` project and activate the Python virtual environment.

Install dependencies:

```bash
pip install -r requirements.txt
```
Start Flask:

```bash
python ml_service.py
```
### 3. Start the Spring Boot Backend

Open the `threat-detection` project in IntelliJ IDEA.

Make sure PostgreSQL and the ML service are running.

Run the Spring Boot application.

The backend will start on:

```text
http://localhost:8080
```
The security dashboard will be available at:

```text
http://localhost:8080/dashboard.html
```

### Verify the application

Check the Spring Boot health endpoint:

```text
GET http://localhost:8080/health
```

Expected response:

```text
Threat Detection Service is running
```

The ML service health endpoint is:

```text
GET http://localhost:5000/health
```

Expected response:

```json
{
  "status": "ML service is running"
}
```
## API Reference

### Authentication

#### Register a New User

**POST** `/auth/register`

Creates a new user account with a BCrypt-hashed password.

**Request:**

```json
{
  "username": "newuser",
  "password": "TestPassword",
}
```

**Response — 201 Created:**

```text
User registered successfully
```

**Response — 409 Conflict:**

```text
Username already taken
```

---

### Health Check

#### Check Backend Health

**GET** `/health`

Returns the current status of the Spring Boot backend.

No authentication required.

**Response — 200 OK:**

```text
Threat Detection Service is running
```

---

### Role-Based Access Control

All protected Spring Boot endpoints use HTTP Basic Authentication.

#### Admin-Only Test Endpoint

**GET** `/admin/ping`

Requires the `ADMIN` role.

**Response — 200 OK:**

```text
Hello Admin — you have the correct role.
```

A user without the `ADMIN` role receives:

```text
403 Forbidden
```

---

#### Analyst/Admin Test Endpoint

**GET** `/analyst/ping`

Requires either the `ANALYST` or `ADMIN` role.

**Response — 200 OK:**

```text
Hello Analyst/Admin — you have the correct role.
```

A user without the required role receives:

```text
403 Forbidden
```

---

### Security Events

#### Get Recent Security Events

**GET** `/security/events`

Requires the `ANALYST` or `ADMIN` role.

Returns the 50 most recent security events.

**Example Response:**

```json
[
  {
    "id": 26,
    "username": "testuser",
    "eventType": "LOGIN_FAILED",
    "ipAddress": "127.0.0.1",
    "deviceInfo": "PostmanRuntime",
    "timestamp": "2026-08-22T13:31:58"
  }
]
```

---

### Threats

#### Get Detected Threats

**GET** `/security/threats`

Requires the `ANALYST` or `ADMIN` role.

Returns detected threats ordered from newest to oldest.

**Example Response:**

```json
[
  {
    "id": 20,
    "eventId": 20,
    "threatType": "BRUTE_FORCE",
    "riskScore": 100,
    "modelConfidence": null,
    "createdAt": "2026-08-22T13:31:58"
  }
]
```

When the ML service is available, `modelConfidence` contains the ML suspicious probability.

When the ML service is unavailable, the rule engine continues operating and `modelConfidence` is `null`.

---

### Security Alerts

#### Get Security Alerts

**GET** `/security/alerts`

Requires the `ANALYST` or `ADMIN` role.

Returns generated alerts ordered from newest to oldest.

**Example Response:**

```json
[
  {
    "id": 7,
    "threatId": 20,
    "severity": "HIGH",
    "status": "OPEN",
    "description": "HIGH severity BRUTE_FORCE detected. Final risk score: 100/100 (rule: 100, model confidence: unavailable)",
    "createdAt": "2026-08-22T13:31:58"
  }
]
```

---

### Security Dashboard

#### Get Dashboard Summary

**GET** `/security/dashboard/summary`

Requires the `ANALYST` or `ADMIN` role.

Returns aggregate security statistics and the ten most recent alerts.

**Example Response:**

```json
{
  "totalEvents": 26,
  "totalThreats": 20,
  "totalAlerts": 7,
  "highSeverityCount": 5,
  "mediumSeverityCount": 2,
  "lowSeverityCount": 0,
  "recentAlerts": [
    {
      "id": 7,
      "threatId": 20,
      "severity": "HIGH",
      "status": "OPEN",
      "description": "HIGH severity BRUTE_FORCE detected. Final risk score: 100/100 (rule: 100, model confidence: unavailable)",
      "createdAt": "2026-08-22T13:31:58"
    }
  ]
}
```

---

### Dashboard Frontend

#### Security Dashboard

**GET** `/dashboard.html`

Loads the security dashboard frontend.

URL:

```text
http://localhost:8080/dashboard.html
```

The dashboard page itself is publicly accessible, but security data is protected by backend role-based authorization.

Users must provide valid credentials with the required `ANALYST` or `ADMIN` role to view protected dashboard data.

---

### ML Service

The Python Flask machine-learning service runs separately from the Spring Boot backend on port `5000`.

#### Check ML Service Health

**GET** `http://localhost:5000/health`

Returns the current status of the ML service.

**Response — 200 OK:**

```json
{
  "status": "ML service is running"
}
```

---

#### Predict Suspicious Activity

**POST** `http://localhost:5000/predict`

Accepts the features used by the trained Random Forest model and returns a threat prediction.

**Request:**

```json
{
  "failed_attempts": 6,
  "login_hour": 2,
  "new_ip": 1,
  "new_device": 1,
  "location_changed": 0,
  "requests_per_minute": 6
}
```

**Response — 200 OK:**

```json
{
  "prediction": "suspicious",
  "suspicious_probability": 1.0,
  "model_version": "random_forest_v1"
}
```

If a required feature is missing, the ML service returns:

```json
{
  "error": "Missing features: ['login_hour']"
}
```

with HTTP status:

```text
400 Bad Request
```

---

### Authentication Notes

The application does **not** implement a separate custom `/auth/login` endpoint.

Protected Spring Boot endpoints use **HTTP Basic Authentication** with the registered username and password.

Example credentials used during testing:

```text
Username: testuser
Password: <test-password>
Role: ADMIN
```

For a production deployment, credentials should not be exposed in documentation or source-controlled files.

A user with insufficient privileges receives:

```text
403 Forbidden
```

An invalid username or password receives:

```text
401 Unauthorized
```
## ML Model Summary

The machine-learning component is designed to identify suspicious login behavior from security-related features extracted from authentication events.

### Dataset

The model was trained using a synthetic login-event dataset containing:

- 2,000 total records
- 1,800 normal login events
- 200 suspicious login events

The dataset was generated specifically for the project and is not based on real historical authentication data.

### Features

The following features are used by the machine-learning model:

| Feature | Description |
|---|---|
| `failed_attempts` | Number of failed login attempts observed within the analysis window |
| `login_hour` | Hour of the login attempt |
| `new_ip` | Indicates whether the login originated from a new IP address |
| `new_device` | Indicates whether the login originated from a new device |
| `location_changed` | Indicates whether the login location changed |
| `requests_per_minute` | Number of requests observed per minute |

### Algorithm

Two classification algorithms were evaluated during model training:

- Logistic Regression
- Random Forest

The **Random Forest** classifier was selected for the final ML service and saved as:

```text
threat_model.pkl
```

The feature ordering used by the model is stored in:

```text
model_features.pkl
```

### Model Performance

The Phase 7 training results showed perfect classification performance on the evaluation dataset.

#### Logistic Regression

| Metric | Score |
|---|---:|
| Precision | 1.00 |
| Recall | 1.00 |
| F1 Score | 1.00 |

#### Random Forest

| Metric | Score |
|---|---:|
| Precision | 1.00 |
| Recall | 1.00 |
| F1 Score | 1.00 |

The Random Forest model was selected for the deployed ML service.

### Confusion Matrix

The training evaluation also produced confusion matrices for the tested classifiers.

The Random Forest confusion matrix from Phase 7 is included below.

<img src="./threat-detection/docs/images/random-forest-confusion-matrix.png" alt="Random Forest Confusion Matrix">

### ML Service Output

The trained Random Forest model is exposed through the Python Flask REST service.

For suspicious activity, the service returns a response similar to:

```json
{
  "prediction": "suspicious",
  "suspicious_probability": 1.0,
  "model_version": "random_forest_v1"
}
```

The Java Spring Boot backend uses this probability as the ML model confidence when calculating the final security risk.

> **Note:** The perfect evaluation scores were obtained using a synthetic dataset. They should not be interpreted as evidence of production-level ML performance on real-world security data.

## Design Decisions & Tradeoffs

### Synthetic Dataset

The machine-learning model was trained and evaluated using a synthetic dataset rather than real historical cybersecurity data.

This allowed the complete ML pipeline to be developed and tested safely without exposing sensitive security data. However, the model's performance on synthetic data does not guarantee the same performance on real-world authentication activity.

### Rule-Based and ML Risk Combination

The system combines deterministic rule-based detection with machine-learning predictions.

The final risk score currently uses a simple 50/50 weighting between the deterministic rule score and the ML model confidence.

This approach is easy to understand and implement, but the weights have not been empirically tuned using production security data.

### Location Change Detection

The `locationChanged` feature is currently hardcoded because the system does not perform real geolocation lookup.

Future versions can derive this feature by comparing login locations using IP geolocation or another trusted location service.

### Rate Limiting

The application uses an in-memory rate limiter.

This is sufficient for local development and a single application instance, but it is not distributed-safe. In a multi-instance deployment, each instance would maintain its own rate-limit state.

### Authentication

Protected backend endpoints use HTTP Basic Authentication during local development.

Basic Authentication must be combined with HTTPS in a production environment because credentials must not be transmitted over an unencrypted connection.

A production deployment could instead use JWT-based authentication or another modern token-based authentication mechanism.

### ML Service Availability

The Spring Boot backend is designed to continue operating when the Python ML service is unavailable.

When ML predictions cannot be obtained, the deterministic rule engine continues to calculate the threat risk. This improves system availability but means that ML-based confidence is unavailable during an ML-service outage.

## Future Improvements

### Real Behavioral Baselines

Build behavioral profiles from real login history for each user, including normal login times, IP addresses, devices, locations, and request patterns.

This would allow the system to detect deviations from an individual user's normal behavior rather than relying only on fixed thresholds.

### JWT Authentication

Replace HTTP Basic Authentication with JWT-based authentication for production deployments.

JWTs would provide a more suitable token-based authentication mechanism for a modern distributed application.

### Redis-Backed Rate Limiting

Replace the current in-memory rate limiter with Redis-backed rate limiting.

This would allow rate-limit state to be shared across multiple backend instances and make the protection distributed-safe.

### ML Retraining Pipeline

Develop an automated ML retraining pipeline using real, properly anonymized security data.

The pipeline could periodically evaluate new data, retrain the model, compare performance against the current model, and deploy an improved model when appropriate.

### Geolocation Lookup

Add IP-based geolocation lookup to determine whether a login originates from an unusual location.

This would allow the currently hardcoded `locationChanged` feature to be calculated from actual login-location information.

## Security Considerations

### BCrypt Password Hashing

User passwords are never stored as plaintext passwords.

The application uses BCrypt password hashing before storing passwords in PostgreSQL.

### Role-Based Access Control

Protected security endpoints use role-based authorization.

`ADMIN` users can access administrative functionality, while security monitoring endpoints require either the `ANALYST` or `ADMIN` role.

Unauthorized users receive `401 Unauthorized` when authentication fails, while authenticated users without the required role receive `403 Forbidden`.

### Rate Limiting

The application uses rate limiting to help reduce repeated authentication attempts and mitigate brute-force activity.

The current implementation uses an in-memory rate limiter and is therefore intended for local development or a single application instance.

### Input Validation

Registration requests use validation to ensure that incoming user data satisfies the required constraints before being processed by the backend.

### Graceful ML Degradation

The Spring Boot backend does not depend entirely on the ML service being available.

If the Python ML service is unavailable, the deterministic rule engine continues to detect threats and calculate risk scores.

This allows the security pipeline to continue operating even when the ML component is temporarily unavailable.

## Explainable Risk Breakdown

Each alert includes a structured breakdown of the factors that contributed to its risk score, combining signals from both the deterministic rule engine and the Random Forest ML model.

The ML explanation uses the Random Forest's global feature importances together with the deviation of each input feature from a defined normal reference value. The resulting contribution score is used to rank the factors as HIGH, MEDIUM, or LOW impact.

This is an approximation of feature-level explainability rather than a full SHAP-based per-prediction explanation. It gives security analysts visibility into why an event was considered suspicious instead of presenting only an opaque risk score.

Example contributing factors include:

- Failed login attempts
- Requests per minute
- Login hour
- New IP address
- New device
- Location change

The alert API exposes these factors through the `riskBreakdown` field.