# hello-service (ECS Fargate ready)

A deliberately small Spring Boot service, with everything around it that you need to run it on AWS ECS Fargate: health checks, a multi-stage Docker image, a task definition and a CI workflow. The app itself is one endpoint. The point is the packaging and deployment setup, which is what usually takes the time.

Published by Alpha Solutions as a portfolio sample. MIT licensed.

## What's in here

| Path | What it does |
|------|--------------|
| `src/` | Spring Boot 3.5 / Java 21 app: `GET /api/greetings/{name}` plus actuator health |
| `Dockerfile` | Multi-stage build (Maven, then a JRE-only image), non-root user, healthcheck |
| `docker-compose.yml` | Run the same image locally |
| `deploy/ecs-task-definition.json` | Fargate task definition with `<PLACEHOLDERS>` for account and region |
| `deploy/github-actions-ci.yml` | GitHub Actions workflow (copy to `.github/workflows/ci.yml` to enable it) |

## Run locally

```bash
mvn spring-boot:run
# or
docker compose up --build
```

```bash
curl localhost:8080/api/greetings/Nimal
# {"message":"Hello, Nimal!"}

curl localhost:8080/actuator/health
# {"status":"UP","groups":["liveness","readiness"]}
```

Config comes from environment variables, so the same image works in every environment:

| Variable | Default | Purpose |
|----------|---------|---------|
| `PORT` | `8080` | HTTP port |
| `APP_GREETING` | `Hello` | Greeting prefix |
| `APP_ENV` | `local` | Shown in `/actuator/info` |

Only `health` and `info` are exposed over HTTP. Liveness and readiness probes are at `/actuator/health/liveness` and `/actuator/health/readiness`. Shutdown is graceful, so ECS can drain in-flight requests on deploys.

## Tests

```bash
mvn test
```

Controller tests use `@WebMvcTest`. `HealthEndpointTest` boots the full app and checks the health and probe endpoints, because the ECS health check depends on them, and also checks that other actuator endpoints are not exposed.

## Deploying to ECS Fargate

This is the order I normally do it in. Nothing here is created for you, and no AWS account details are stored in the repo.

1. **ECR repository**: `aws ecr create-repository --repository-name hello-service`
2. **Log group**: `aws logs create-log-group --log-group-name /ecs/hello-service`
3. **IAM roles**: an execution role (the managed `AmazonECSTaskExecutionRolePolicy` is enough to pull from ECR and write logs) and a task role for anything the app calls. Put their ARNs into `deploy/ecs-task-definition.json`.
4. **Push the first image**:
   ```bash
   aws ecr get-login-password --region <REGION> | docker login --username AWS --password-stdin <ACCOUNT_ID>.dkr.ecr.<REGION>.amazonaws.com
   docker build -t <ACCOUNT_ID>.dkr.ecr.<REGION>.amazonaws.com/hello-service:latest .
   docker push <ACCOUNT_ID>.dkr.ecr.<REGION>.amazonaws.com/hello-service:latest
   ```
5. **Register the task definition**: `aws ecs register-task-definition --cli-input-json file://deploy/ecs-task-definition.json`
6. **Cluster, load balancer, service**: create an ECS cluster, an Application Load Balancer with a target group (type `ip`, port 8080, health check path `/actuator/health`), then a Fargate service in private subnets with a security group that only accepts traffic from the ALB.
7. **Turn on CI deploys (optional)**:
   - create an IAM role that GitHub can assume through OIDC, allowed to push to ECR and update the ECS service
   - add the repository secret `AWS_DEPLOY_ROLE_ARN`
   - set the repository variable `DEPLOY_ENABLED` to `true`
   - copy `deploy/github-actions-ci.yml` to `.github/workflows/ci.yml` and edit the `env:` block (region, cluster, service names)

After that, each push to `main` runs the tests, builds an image tagged with the commit SHA, pushes it, and rolls the service to a new task definition revision.

## Notes

- 0.25 vCPU and 512 MB is enough for this app. A heavier service will need more, and `MaxRAMPercentage=75` in the Dockerfile keeps the JVM inside whatever memory you give the task.
- Use Secrets Manager or SSM Parameter Store for real secrets (`secrets` block in the task definition) rather than `environment`.
- The workflow uses OIDC instead of long-lived access keys on purpose.

## Need help with something like this?

Dockerising Spring Boot apps and getting them onto ECS is part of what I do.

- [Review AWS costs or deploy your app to ECS](https://www.fiverr.com/alphasolutionsw/review-aws-costs-or-deploy-your-app-to-ecs)
- [Design Spring Boot microservices or review your architecture](https://www.fiverr.com/alphasolutionsw/design-spring-boot-microservices-or-review-architecture)
- [Alpha Solutions on Fiverr](https://www.fiverr.com/alphasolutionsw)
