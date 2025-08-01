build: lint
	docker compose build

run:
	docker compose up -d

stop:
	docker compose down -v

lint:
	./gradlew checkstyleMain checkstyleTest

.PHONY: build