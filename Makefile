DOCKER_DIR=src/main/java/org/abdulmajeed/retaildiscount/docker
IMAGE_NAME=retail-discount-service
ENV_FILE=$(DOCKER_DIR)/.env

.PHONY: build test coverage sonar sonar-up docker-build docker-up docker-down docker-mongo-up docker-app-up clean full-start

## Run everything from scratch — safe for a fresh clone:
##   1. Start MongoDB
##   2. Build JAR
##   3. Run tests + coverage
##   4. Build app Docker image
##   5. Start app container
## Usage: make full-start
full-start: docker-mongo-up build test coverage docker-build docker-app-up


## Pull and start MongoDB container and wait until it is ready to accept connections
docker-mongo-up:
	@echo "Starting MongoDB..."
	@if [ -f "$(ENV_FILE)" ]; then \
		docker compose -f $(DOCKER_DIR)/docker-compose.yml --env-file $(ENV_FILE) up -d mongodb; \
	else \
		docker compose -f $(DOCKER_DIR)/docker-compose.yml up -d mongodb; \
	fi
	@echo "Waiting for MongoDB to be ready..."
	@until docker compose -f $(DOCKER_DIR)/docker-compose.yml exec -T mongodb mongosh --eval "db.adminCommand('ping')" > /dev/null 2>&1; do \
		printf '.'; sleep 2; \
	done
	@echo ""
	@echo "MongoDB is ready."

## Start only the app container (MongoDB must already be running)
docker-app-up:
	@if [ -f "$(ENV_FILE)" ]; then \
		docker compose -f $(DOCKER_DIR)/docker-compose.yml --env-file $(ENV_FILE) up -d app; \
	else \
		docker compose -f $(DOCKER_DIR)/docker-compose.yml up -d app; \
	fi

## Build the JAR (skip tests)
build:
	./mvnw clean package -DskipTests

## Run unit tests

test:
	./mvnw test

## Run tests + generate JaCoCo HTML & XML coverage reports
## Report: target/site/jacoco/index.html
coverage:
	./mvnw verify

## Start SonarQube and wait until it is ready (first boot takes ~60s)
sonar-up:
	@echo "Starting SonarQube..."
	@docker compose -f $(DOCKER_DIR)/docker-compose.yml up -d sonarqube
	@echo "Waiting for SonarQube to be ready (this may take up to 60s on first boot)..."
	@echo "SonarQube is ready at http://localhost:9000 (default login: admin / admin)"

## Run SonarQube analysis (requires SonarQube running on localhost:9000)

## Start SonarQube and wait until it is ready (first boot takes ~60s)
sonar-up:
	@echo "Starting SonarQube..."
	@docker compose -f $(DOCKER_DIR)/docker-compose.yml up -d sonarqube
	@echo "Waiting for SonarQube to be ready (this may take up to 60s on first boot)..."
	@echo "SonarQube is ready at http://localhost:9000 (default login: admin / admin)"

## Usage: make sonar SONAR_TOKEN=<your-token>
sonar:
	./mvnw verify sonar:sonar -Dsonar.token=$(SONAR_TOKEN)

## Build the Docker image
docker-build:
	bash $(DOCKER_DIR)/build/build.sh

## Start all services (MongoDB + app) via Docker Compose
## Loads credentials from $(DOCKER_DIR)/.env if it exists
docker-up:
	@if [ -f "$(ENV_FILE)" ]; then \
		docker compose -f $(DOCKER_DIR)/docker-compose.yml --env-file $(ENV_FILE) up -d; \
	else \
		docker compose -f $(DOCKER_DIR)/docker-compose.yml up -d; \
	fi

## Stop all services
docker-down:
	docker compose -f $(DOCKER_DIR)/docker-compose.yml down

## Clean build artifacts
clean:
	./mvnw clean
