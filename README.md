# Plant Care Manager

[![Java CI with Maven](https://github.com/moein373/plantcaremanager/actions/workflows/maven.yml/badge.svg)](https://github.com/moein373/plantcaremanager/actions/workflows/maven.yml)
[![Coverage Status](https://coveralls.io/repos/github/moein373/plantcaremanager/badge.svg?branch=main)](https://coveralls.io/github/moein373/plantcaremanager?branch=main)

A small Java Swing desktop application for managing household plants and their watering information, developed with test-driven development, build automation and continuous integration.

Each plant has an id, a name, a location, a watering interval in days and a last watered date. Plants are stored in MongoDB.

## Features

- Add a plant
- View all plants
- Update a plant
- Mark a plant as watered
- Delete a plant

## Requirements

- Java 17
- Maven
- Docker, for running MongoDB

## Build and test

Run the unit tests:

```bash
mvn clean verify
```

Run the unit tests with JaCoCo code coverage:

```bash
mvn clean verify -Pjacoco
```

Run mutation testing with PIT:

```bash
mvn clean verify -Pmutation-testing
```

## Run MongoDB

Start MongoDB with Docker Compose:

```bash
docker compose up -d
```

Stop MongoDB:

```bash
docker compose down
```
