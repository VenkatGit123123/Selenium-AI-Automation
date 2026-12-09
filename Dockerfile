FROM maven:3.9.15-eclipse-temurin-25-alpine

RUN apk add --no-cache chromium chromium-chromedriver

WORKDIR /app
COPY pom.xml .
COPY src ./src

ENV headless=true
ENV browser=chrome
ENV CHROME_BIN=/usr/bin/chromium
ENV CHROMEDRIVER=/usr/bin/chromedriver

CMD ["mvn", "clean", "test"]
