#!/bin/bash
mvn clean spring-boot:run -Dspring-boot.run.additional-classpath-elements=../stack/stammdaten -Dspring-boot.run.jvmArguments="-Dspring.profiles.active=local,no-security"
