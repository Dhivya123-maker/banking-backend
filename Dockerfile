FROM eclipse-temurin:17-jre

WORKDIR /app

# Copy the JAR file
COPY target/bank-backend-1.0.0.jar app.jar

# Expose port
EXPOSE 8080

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]