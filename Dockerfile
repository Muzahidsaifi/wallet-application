# Base image
FROM eclipse-temurin:17-jdk


# Working directory
WORKDIR /app

# Copy project files
COPY . .

# Build (agar Gradle/ Maven project hai to)
# RUN ./gradlew build

# Expose port
EXPOSE 8080

# Run the app
CMD ["java", "-jar", "your-app.jar"]
