FROM eclipse-temurin:21-jdk-jammy

RUN apt-get update && apt-get install -y \
    maven \
    nodejs \
    npm \
    mysql-server \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app

EXPOSE 8080 3000 3306

CMD ["bash"]
