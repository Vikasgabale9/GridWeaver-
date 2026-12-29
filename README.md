⚡ GridWeaver

Virtual Thread IoT Microgrid State Engine

GridWeaver is a full-stack IoT-based microgrid management platform designed to monitor, manage, and coordinate distributed grid infrastructure. It combines a Spring Boot backend with a React dashboard to provide grid-node management, battery monitoring, regional power balancing, telemetry processing, and real-time infrastructure visualization.

The project is being developed through a structured 9-phase engineering roadmap, with an emphasis on scalable backend architecture, secure APIs, asynchronous event processing, and interactive grid visualization.

---

🚀 Project Status

Current Development Phase: Phase 2 – Grid Node Management

Phase| Module| Status
Phase 1| Backend Foundation| Implementation Complete – Verification Pending
Phase 2| Grid Node Management| Implemented – Integration Verification Pending
Phase 3| Next Development Module| Planned
Phase 4| Next Development Module| Planned
Phase 5| Next Development Module| Planned
Phase 6| Next Development Module| Planned
Phase 7| Next Development Module| Planned
Phase 8| Next Development Module| Planned
Phase 9| Final Integration & Release| Planned

Note: Implementation completion does not imply that all automated tests or end-to-end integration checks have passed.

---

✨ Implemented Features

1. Backend Foundation

- Spring Boot backend architecture.
- JWT-based stateless authentication.
- BCrypt password hashing.
- Centralized API exception handling.
- Request validation and standardized API error responses.
- Configurable database, security, CORS, and Kafka settings.
- Customer and battery management foundations.
- Regional balancing input validation.

2. Grid Node Management

- Create, retrieve, update, and delete grid nodes.
- Grid node registration with unique codes and names.
- Geographic coordinates (latitude and longitude).
- Node operational status management:
  - ACTIVE
  - WARNING
  - OFFLINE
- Rated power capacity management.
- Search by node name or code.
- Status-based filtering.
- Server-side pagination.
- JWT-protected backend operations.

3. Dashboard & Visualization

- React-based grid management dashboard.
- Backend-connected grid node data.
- Interactive grid map using Leaflet.
- Grid node map markers.
- Automatic map positioning based on node coordinates.
- Battery monitoring dashboard.
- Regional power balancing interface.
- Event log and telemetry visualization.

---

🛠️ Technology Stack

Backend

- Java 21
- Spring Boot 3.5.16
- Spring Security
- Spring Data JPA / Hibernate
- MySQL
- Apache Kafka
- Spring WebSocket
- JWT (JSON Web Token)
- Spring State Machine
- Maven
- Lombok
- OpenAPI / Swagger

Frontend

- React 19
- JavaScript
- Vite
- Leaflet
- React Leaflet
- STOMP.js
- CSS

Infrastructure & Integration

- MySQL Database
- Apache Kafka
- REST APIs
- WebSocket Communication
- Environment-based Configuration

---

🏗️ Project Structure

GridWeaver/
│
├── backend/
│   ├── .mvn/
│   ├── src/
│   │   ├── main/
│   │   └── test/
│   ├── .env.example
│   ├── mvnw
│   ├── mvnw.cmd
│   └── pom.xml
│
├── frontend/
│   ├── public/
│   ├── src/
│   │   ├── assets/
│   │   ├── components/
│   │   ├── services/
│   │   ├── App.jsx
│   │   ├── App.css
│   │   └── main.jsx
│   ├── package.json
│   └── vite.config.js
│
├── other/
│   └── project-notes/
│
└── PHASE1_NOTES.md

---

⚙️ Local Development Setup

Prerequisites

- Java 21+
- Maven (or Maven Wrapper)
- Node.js and npm
- MySQL 8+
- Apache Kafka

1. Clone the Repository

git clone https://github.com/Vikasgabale9/GridWeaver-.git

cd GridWeaver-

2. Configure Backend

cd backend

Copy the environment template:

cp .env.example .env

Configure your local environment variables:

SPRING_PROFILES_ACTIVE=dev

DB_URL=jdbc:mysql://localhost:3306/gridweaver
DB_USERNAME=root
DB_PASSWORD=your_database_password

JWT_SECRET=your_random_secret_of_at_least_32_bytes
JWT_EXPIRATION_MS=3600000

KAFKA_BOOTSTRAP_SERVERS=localhost:9092
KAFKA_CONSUMER_GROUP_ID=gridweaver-group

APP_CORS_ALLOWED_ORIGINS=http://localhost:5173
JPA_SHOW_SQL=true

Create the MySQL database:

CREATE DATABASE gridweaver;

Ensure MySQL and Kafka are running before starting the application.

Important: Spring Boot does not automatically load ".env" files. Export the variables or configure your IDE to load them.

3. Start Backend

Linux / macOS:

./mvnw spring-boot:run

Windows:

mvnw.cmd spring-boot:run

4. Start Frontend

Open another terminal:

cd frontend

npm install

npm run dev

Frontend development server:

http://localhost:5173

---

🧪 Verification Status

The following checks are still required before declaring the current implementation fully verified:

- [ ] Run backend Maven test suite.
- [ ] Verify MySQL connectivity and persistence.
- [ ] Verify JWT authentication and protected endpoints.
- [ ] Test Grid Node CRUD APIs.
- [ ] Verify search, filtering, and pagination.
- [ ] Verify React-to-Spring Boot integration.
- [ ] Verify grid map updates after node modifications.
- [ ] Run frontend production build.
- [ ] Perform complete end-to-end integration testing.

---

🗺️ Development Roadmap

GridWeaver follows a nine-phase development plan.

The current focus is completing and verifying Grid Node Management before moving to the next development phase.

Future phases will extend the platform's grid infrastructure, event processing, monitoring, security, and system integration capabilities.

---

🔐 Security Considerations

- JWT-based authentication.
- BCrypt password hashing.
- Configurable CORS policies.
- Centralized API error handling.
- Environment-based credentials.
- Never commit ".env" files, passwords, database credentials, or JWT signing secrets.
- Validate all externally supplied API inputs.

---

📌 Project Information

Attribute| Details
Project| GridWeaver
Category| IoT / Microgrid Management
Architecture| Full-Stack Application
Backend| Java & Spring Boot
Frontend| React & Vite
Database| MySQL
Messaging| Apache Kafka
Roadmap| 9 Phases
Current Phase| Phase 2
Development Status| In Progress

---

👨‍💻 Author

Vikas Gabale

GitHub: "@Vikasgabale9" (https://github.com/Vikasgabale9)

Project Repository: "GridWeaver" (https://github.com/Vikasgabale9/GridWeaver-)

---

GridWeaver – Building a smarter, scalable, and intelligent microgrid management platform.