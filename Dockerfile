# -------------------------
# Stage 1: Build the JAR
# -------------------------
FROM amazoncorretto:17-alpine3.22-jdk AS builder

RUN apk add --no-cache maven

# Copy only necessary files first to leverage Docker cache
#COPY . /app

# Set working directory
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mkdir -p .mvn && chmod -R 777 .mvn

# Build the JAR
RUN mvn clean package -DskipTests

# -------------------------
# Stage 2: Final Spark Runtime
# -------------------------
FROM public.ecr.aws/emr-on-eks/spark/emr-7.2.0:latest

# Switch to root to modify system
USER root

# Create necessary directories including /tmp/spark-events
RUN mkdir -p /home/sparkuser /tmp/spark-events && \
    useradd -u 185 -m -d /home/sparkuser -s /bin/bash sparkuser && \
    chown -R sparkuser:sparkuser /home/sparkuser /tmp/spark-events && \
    chmod -R 755 /tmp/spark-events

# Copy the JAR from the builder stage to the correct EMR Spark location
COPY --from=builder --chown=sparkuser:sparkuser /app/target/spark-emr-hello-app-2.7.0.jar /usr/lib/spark/jars/

# Switch to non-root user and set environment
USER sparkuser
WORKDIR /home/sparkuser

# Set fallback environment variables
ENV HOME=/home/sparkuser \
    HADOOP_USER_NAME=sparkuser \
    SPARK_HOME=/usr/lib/spark