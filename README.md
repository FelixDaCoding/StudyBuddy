# StudyBuddy — Smart Group Study Platform

Team Delta (Kent Geremie De Ama · Felix Kristian Ponce · Archangel Cambarihan)
CIT-U · College of Computer Studies · Department of Information Technology

A peer-to-peer study platform for CIT-U students. It matches study partners by subjects, schedule and study style, rewards students for sharing good notes, and lets students book peer tutors.

## Run it

Requirements: Java 17+, Maven, and MySQL (or no MySQL at all; see option B).

**A. With MySQL** (uses `src/main/resources/application.properties`: database `dbappdevcambarihan`, user `root`, password `123456`; the database is created automatically)

```bash
mvn spring-boot:run
```

**B. Without MySQL** (in-memory H2 database, reset on every restart)

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

Then open **http://localhost:8080**. On first start the database is seeded with an admin (`admin@cit.edu`), four students/tutors, and five courses. Sign in by clicking an account.

> Opening `index.html` directly (without the server) runs the same app in **demo mode**: sample data that is saved in your browser and follows the same rules as the backend.

## Features (mapped to the functional requirements)

| Module | What you can do | Where |
|---|---|---|
| User management | Register, log in, update profile (study style, availability grid, subjects) | Landing page, **Profile** |
| Course management | Admin adds/removes subjects; students pick subjects for matching | **Courses** (admin), **Profile** |
| Group matching | System ranks classmates by match score; send / accept / decline match requests | **Find Match**, **Requests** |
| Scheduling | Start a study session from an accepted match, live timer, end session | **My Sessions** |
| Tutoring | Ending a session creates a tutor payout (₱100/hr, configurable); students rate tutors 1–5 | **My Sessions**, **Tutor Earnings** |
| Notes (Use case 1) | Upload notes → saved as **pending** with a confirmation message | **Notes → Upload** |
| Review (Use case 2) | Admin approves (awards +50 pts) or rejects with a reason | **Review Notes** (admin) |
| Match request (Use case 3) | Score calculated on send, request created as **pending** | **Find Match** |
| Gamified rewards | +5 pts per unique classmate download; leaderboard; no points for self-downloads or repeats | **Rewards** |
| Tasks & deadlines | Kanban task tracker with due dates (stored in the browser) | **Tasks** |

**Match score** (`MatchRequestService.score`) = same study style **30** + overlapping free time **35** + shared subjects **35** (overlap is measured against the smaller set).

## REST API

All calls that act as a user send the header `X-User-Id: <id>`.

| Method | Path | Notes |
|---|---|---|
| POST | `/api/users` | Register `{fullName, email, preferredStudyStyle, availabilitySchedule, subjects}` |
| POST | `/api/users/login` | `{email}` |
| GET | `/api/users`, `/api/users/{id}` | |
| PUT | `/api/users/{id}` | Own profile only |
| GET/POST/DELETE | `/api/courses[/{id}]` | POST/DELETE admin only |
| GET | `/api/match-requests/suggestions` | Ranked matches for the caller |
| GET/POST | `/api/match-requests` | POST `{targetUserId}` |
| POST | `/api/match-requests/{id}/accept` · `/decline` | Target user only |
| GET/POST | `/api/study-sessions` | POST `{matchRequestId}` (match must be accepted) |
| POST | `/api/study-sessions/{id}/end` | Creates the tutor payout |
| GET/POST | `/api/study-sessions/{id}/rating` | POST `{rating, reviewComment}` (student only, after end) |
| GET | `/api/payouts` | Tutor: own payouts · Admin: all |
| POST | `/api/payouts/{id}/paid` | Admin |
| POST | `/api/notes` | multipart: `title`, `courseCode`, `file` |
| GET | `/api/notes` · `/api/notes/mine` · `/api/notes/pending` | Approved library · own uploads · admin queue |
| POST | `/api/notes/{id}/approve` · `/reject` | Admin; reject body `{reason}` |
| GET | `/api/notes/{id}/download` | Records the download and rewards the uploader |
| GET | `/api/rewards/mine` · `/api/rewards/leaderboard` | |

## Project layout

```
src/main/java/com/citucss/sims
├── Config/DataSeeder.java      seed data for an empty database
├── Controller/                 REST endpoints
├── Entity/                     User, Course, MatchRequest, StudySession, TutorPayout,
│                               TutorRating, Note, NoteDownload, NoteReward
├── Repository/                 Spring Data JPA repositories
└── Service/                    business rules (one per use case area)
src/main/resources/static/index.html   the web app (served at /)
```
