# Target AWS deployment

```
Internet
   │
   ▼
Route 53 (DNSSEC)
   │
   ▼
CloudFront  ── caches/serves the React build (S3 origin)
   │
   ▼
AWS WAF  ── managed rule groups (SQLi, XSS, bad-bots) + custom rate rules
   │
   ▼
Application Load Balancer (public subnet, TLS termination, ACM cert)
   │
   ├──▶ ECS Fargate: auth-service   (private subnet)
   │        │
   │        ├──▶ Amazon DocumentDB / MongoDB Atlas (private subnet, encrypted at rest)
   │        └──▶ Secrets Manager (JWT secret, hash pepper)
   │
   └──▶ ECS Fargate: vote-service   (private subnet)
            │
            ├──▶ Amazon DocumentDB / MongoDB Atlas (separate cluster/DB from auth)
            ├──▶ AWS KMS (customer-managed key, ballot envelope encryption)
            └──▶ Secrets Manager (JWT secret, KMS key ARN)

Cross-cutting:
- VPC with private subnets for both services + databases; only the ALB sits
  in a public subnet.
- Security groups: ALB → services only on the app port; services → DB only
  on the DB port; nothing else ingress.
- CloudWatch Logs (structured audit log stream) → subscription filter → S3
  bucket with Object Lock (WORM) for tamper-evident audit retention.
- CloudTrail enabled account-wide, capturing every KMS Decrypt call (so any
  ballot decryption is independently traceable).
- AWS Config + GuardDuty for continuous security posture monitoring.
- Secrets rotated via Secrets Manager rotation Lambdas (JWT secret, hash
  pepper) on a schedule.
- Multi-AZ for both the ECS services and the database tier — no single AZ
  failure should take voting offline during a live election window.
```

## Scaling note

Election day traffic is extremely spiky (most voters vote in a few hours).
Fargate auto-scaling on request count + CPU, and DocumentDB/Atlas read
replicas for the poll-listing read path, are the first two levers — load
test against a realistic spike profile well before go-live.
