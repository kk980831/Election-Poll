# Secure Election Poll Platform (India + NRI)

A microservices-based election/polling platform where only verified Indian
citizens and NRIs can vote, gated on **one** of: Voter ID (EPIC), Aadhaar,
PAN, or Indian Passport.

This is an MVP reference build — production use for an actual election
requires legal/compliance work described below. It is architected so you can
drop in real verification providers later without rewriting the core.

## Why this shape

You listed Java/Spring Boot microservices, React, MongoDB, and AWS — so:

| Concern | Service | Tech |
|---|---|---|
| Identity verification, voter registration, JWT issuance | `auth-service` | Spring Boot, MongoDB, Spring Security |
| Poll/election definition, ballot casting, tallying | `vote-service` | Spring Boot, MongoDB |
| Voter-facing UI | `frontend` | React |
| Secrets, keys, network isolation | AWS | KMS, Secrets Manager, VPC, WAF, ALB |

Services talk over HTTPS + signed JWTs (short-lived, service-to-service via
mTLS in production). Each has its own MongoDB database — no shared DB, so a
breach in one service doesn't expose the other's data.

## Identity verification — what's real vs. stubbed

`IdentityVerificationService` in `auth-service` is a **stub**. It validates
document *format* (e.g. Aadhaar's Verhoeff checksum, PAN's regex, EPIC
format) and, if it matches, treats it as "verified" for demo purposes. It
never stores the raw number — only a salted SHA-256 hash — so duplicate-vote
detection works without ever holding a real ID number in the clear.

To go live you'd swap the stub for real integrations:
- **Voter ID (EPIC)**: Election Commission of India's National Voters'
  Service Portal API (requires ECI partnership/approval).
- **Aadhaar**: UIDAI e-KYC / Aadhaar Authentication — **only usable by an
  entity licensed by UIDAI as an AUA/KUA**; you cannot legally call this
  directly as a private company without that license. Storing raw Aadhaar
  numbers is restricted under the Aadhaar Act, 2016 — use Virtual ID /
  masked Aadhaar and offline XML e-KYC instead of the number itself.
- **PAN**: NSDL/Protean or Income Tax Department PAN verification API.
- **Passport (for NRIs)**: MEA/Passport Seva API, or DigiLocker-issued
  verifiable credentials, which cover all four document types through one
  consent-based flow and are the practical way to do this legally today.

**This matters legally, not just technically** — an actual binding election
run by a private platform also raises Representation of the People Act
questions; if this is for a real electoral outcome (vs. an internal poll,
club election, or demo/practice project) you'd want election-law counsel
involved before launch, separate from the security engineering here.

## Security layers implemented

1. **Transport**: HTTPS everywhere (terminate TLS at an AWS ALB in front of
   both services); HSTS.
2. **Identity data**: documents are never stored raw — salted + peppered
   SHA-256 hash only (`IdentityHasher`), pepper kept in AWS Secrets Manager,
   not in code or the DB.
3. **At rest**: MongoDB encrypted volumes (AWS EBS encryption / Atlas
   encryption-at-rest) + application-level envelope encryption of the vote
   payload itself (`BallotEncryptionService`, AES-256-GCM with a data key
   wrapped by an AWS KMS customer master key) — so even a DB dump doesn't
   reveal how anyone voted.
4. **Ballot secrecy**: the vote record stores the encrypted choice and a
   *separate*, unlinkable voter-participation record (hash of voter+election
   only, no vote content) — so you can prove someone voted once without
   being able to tie a specific ballot back to them.
5. **Auth**: short-lived JWTs (15 min access / 7 day refresh, rotated),
   password-less — the ID-document verification *is* the login.
6. **Abuse/hacking mitigation**: rate limiting on verification attempts
   (`RateLimitFilter` stub, backed by Redis/DynamoDB in production), account
   lockout after repeated mismatches, AWS WAF in front of the ALB
   (SQLi/XSS managed rule sets + custom rate rules), audit logging of every
   verification and vote-cast event (append-only, shipped to CloudWatch).
7. **One-person-one-vote**: unique compound index on
   `(electionId, voterIdHash)` in `vote-service` — a duplicate insert fails
   at the database level, not just in application logic.

## API routes

**auth-service** (port 8081)

| Method | Path | Auth | Purpose |
|---|---|---|---|
| POST | `/api/auth/register` | none (rate-limited) | Verify a document, create the voter, return JWTs |
| POST | `/api/auth/refresh` | none (valid refresh token in body) | Exchange a refresh token for a new access + refresh pair |
| GET | `/api/auth/me` | Bearer access token | The signed-in voter's own non-sensitive profile |

**vote-service** (port 8082)

| Method | Path | Auth | Purpose |
|---|---|---|---|
| GET | `/api/polls` | none | List all polls |
| GET | `/api/polls/{id}` | none | Get one poll's detail |
| POST | `/api/polls` | `X-Admin-Key` header | Create a poll |
| GET | `/api/polls/{id}/results` | `X-Admin-Key` header | Decrypt + tally every ballot for a poll |
| POST | `/api/votes/{pollId}` | Bearer access token | Cast a vote (body: `{ "choice": "..." }`) |
| GET | `/api/votes/{pollId}/status` | Bearer access token | Whether the signed-in voter has already voted |

`X-Admin-Key` is a shared secret (`ADMIN_KEY` env var) — fine for an MVP, but
swap for a real `admin` role claim issued only to election officials before
production.

**Frontend routes** (React Router)

| Path | Page | Guarded? |
|---|---|---|
| `/` | Landing page | no |
| `/register` | Identity verification form | no |
| `/vote` | Voting booth (lists open polls) | requires a verified session |
| `/results/:pollId` | Tally view (prompts for admin key) | no |
| `/admin/new-poll` | Create-poll form (prompts for admin key) | no |

## Quick start with Docker

The fastest way to see it running:

```bash
cp .env.example .env    # then fill in JWT_SECRET, HASH_PEPPER, ADMIN_KEY, and
                         # KMS_KEY_ID + your AWS credentials if you want voting to work
docker compose up --build
```

This brings up MongoDB, both Spring Boot services, and the frontend (built
and served via nginx) together. Open http://localhost:5173.

Without real AWS credentials in `.env`, registration, browsing polls, and
the admin flows all work — only the actual vote-casting step (which calls
AWS KMS) will fail until you provide them.

## Running locally

Each service is a normal Spring Boot Maven project:

```bash
cd backend/auth-service && mvn spring-boot:run   # port 8081
cd backend/vote-service && mvn spring-boot:run   # port 8082
cd frontend && npm install && npm run dev           # port 5173
```

You'll need local MongoDB instances (or `docker run -p 27017:27017 mongo`)
and to set these environment variables (see each service's `application.yml`):

- `auth-service`: `JWT_SECRET` (32+ chars), `HASH_PEPPER` (any secret string)
- `vote-service`: `JWT_SECRET` (same value as auth-service), `KMS_KEY_ID`
  (a real AWS KMS key ARN — this is the one piece that needs a real AWS
  account even locally, since ballot encryption calls KMS directly),
  `ADMIN_KEY` (any secret string — used for poll creation and results)
- `frontend`: copy `.env.example` to `.env` if you're not using the
  default `localhost:8081` / `localhost:8082` ports

See `infra/aws-architecture.md` for the target AWS deployment topology.

## Running the tests

Each backend service has its own unit tests — format validation and hash
domain-separation for `auth-service`, and poll-window / duplicate-vote /
encryption-call behavior for `vote-service`:

```bash
cd backend/auth-service && mvn test
cd backend/vote-service && mvn test
```

These run without MongoDB or AWS — the repositories and KMS client are
mocked, so they test the business logic in isolation.
