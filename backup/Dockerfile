# -------------------------
# Stage 1: Build the JAR
# -------------------------
FROM maven:3.9.11-amazoncorretto-11-debian AS builder

# Set working directory
WORKDIR /app

# Copy only necessary files first to leverage Docker cache
COPY pom.xml ./
COPY src ./src

# Build the JAR
RUN mvn clean package -DskipTests

# -------------------------
# Stage 2: Final Spark Runtime
# -------------------------
FROM public.ecr.aws/emr-on-eks/spark/emr-7.8.0:latest

# Switch to root to modify system
USER root

# Create necessary directories including /tmp/spark-events
RUN mkdir -p /opt/spark/jars /opt/spark/work-dir /home/sparkuser /tmp/spark-events && \
    useradd -u 185 -m -d /home/sparkuser -s /bin/bash sparkuser && \
    chown -R sparkuser:sparkuser /opt/spark /home/sparkuser /tmp/spark-events && \
    chmod -R 755 /opt/spark /tmp/spark-events

# Copy the JAR from the builder stage
COPY --from=builder /app/target/spark-emr-hello-app-2.7.0.jar /opt/spark/jars/spark-emr-hello-app-2.7.0.jar

# Switch to non-root user and set environment
USER sparkuser
WORKDIR /opt/spark/work-dir

# Set fallback environment variables
ENV HOME=/home/sparkuser \
    HADOOP_USER_NAME=testuser \
    JAVA_TOOL_OPTIONS="-Djava.security.auth.login.config=/dev/null"

ENTRYPOINT ["/usr/bin/spark-submit"]
