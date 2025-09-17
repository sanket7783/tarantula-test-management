# Tarantula Test Management - Spring Boot Port (Java 11)

A modern Spring Boot application that replicates the functionality of the original Ruby on Rails Tarantula Test Management system, compatible with Java 11.

## Original Repository
Based on: https://github.com/sanket7783/tarantula

## About

Tarantula is an agile test management tool designed for managing software testing in agile software projects. This Spring Boot port maintains the core functionality while leveraging modern Java technologies and is fully compatible with Java 11.

## Features

- **Project Management**: Create and manage test projects with user assignments
- **Test Case Management**: Create, edit, and organize test cases with steps
- **Test Execution**: Track test execution results and progress
- **Requirements Traceability**: Link test cases to requirements
- **Test Areas**: Organize tests by functional areas
- **Tagging System**: Categorize and filter test cases using tags
- **User Management**: Role-based access control (Admin, Manager, Tester)
- **Reporting**: Basic test execution reporting and analytics

## Technology Stack

- **Backend**: Spring Boot 2.7.14, Spring Security, Spring Data JPA
- **Frontend**: Thymeleaf templates, Bootstrap 5, Font Awesome
- **Database**: H2 (development), MySQL (production)
- **Build Tool**: Maven
- **Java Version**: 11 (LTS)

## Prerequisites

- Java 11 or higher (LTS recommended)
- Maven 3.6 or higher
- MySQL 8.0+ (for production) - optional

## Quick Start

### Running the Application

1. **Extract the ZIP file**
   ```bash
   unzip tarantula-test-management.zip
   cd tarantula-test-management
   ```

2. **Build the application**
   ```bash
   mvn clean compile
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

4. **Access the application**
   - Open browser and go to: http://localhost:8080
   - Default login: `admin` / `admin`

### Database Configuration

#### Development (H2 Database)
The application uses H2 in-memory database by default. Access H2 console at:
- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:tarantula`
- Username: `sa`
- Password: (empty)

#### Production (MySQL)
To use MySQL in production, update `application.yml`:

```yaml
spring:
  profiles:
    active: production
  datasource:
    url: jdbc:mysql://localhost:3306/tarantula
    username: your_username
    password: your_password
```

## Project Structure

```
tarantula-test-management/
├── src/
│   ├── main/
│   │   ├── java/com/tarantula/
│   │   │   ├── TarantulaApplication.java      # Main application class
│   │   │   ├── config/                       # Configuration classes
│   │   │   ├── controller/                   # Web controllers
│   │   │   ├── model/                        # JPA entities
│   │   │   ├── repository/                   # Data repositories
│   │   │   └── service/                      # Business logic services
│   │   └── resources/
│   │       ├── templates/                    # Thymeleaf templates
│   │       ├── static/                       # CSS, JS, images
│   │       ├── application.yml               # Configuration
│   │       └── data.sql                      # Sample data
│   └── test/                                 # Test classes
├── pom.xml                                   # Maven configuration
└── README.md                                 # This file
```

## Core Entities

- **User**: System users with role-based permissions
- **Project**: Test management projects
- **Case**: Individual test cases with steps
- **Execution**: Test execution sessions
- **TestArea**: Organizational areas for grouping tests
- **Requirement**: System requirements linked to test cases
- **TestSet**: Collections of related test cases
- **Tag**: Labels for categorizing test cases

## Default Users

The application comes with default users:
- **admin** / **admin** (Administrator)
- **testuser** / **test** (Tester)

## API Endpoints

### REST API
- `GET /projects/api` - List user projects
- `GET /projects/{id}/api` - Get project details
- `GET /cases/api?projectId={id}` - List cases for project
- `GET /cases/{id}/api` - Get case details

### Web Pages
- `/` - Dashboard
- `/projects` - Project management
- `/cases` - Test case management
- `/executions` - Test execution tracking
- `/login` - User authentication

## Java 11 Compatibility

This version has been specifically configured for Java 11:
- Uses Spring Boot 2.7.14 (compatible with Java 11)
- Uses `javax.persistence.*` instead of `jakarta.persistence.*`
- Compatible with older Spring Security configuration patterns
- Tested with OpenJDK 11 and Oracle JDK 11

## Features Comparison with Original

| Feature | Original Rails | Spring Boot Port | Status |
|---------|---------------|------------------|---------|
| User Management | ✅ | ✅ | Complete |
| Project Management | ✅ | ✅ | Complete |
| Test Case Management | ✅ | ✅ | Complete |
| Test Execution | ✅ | ✅ | Basic |
| Requirements Traceability | ✅ | ✅ | Complete |
| Bug Tracking Integration | ✅ | ❌ | Not Implemented |
| CSV Import/Export | ✅ | ❌ | Not Implemented |
| Advanced Reporting | ✅ | ❌ | Not Implemented |
| Email Notifications | ✅ | ❌ | Not Implemented |

## Development

### Building from Source
```bash
mvn clean package
```

### Running Tests
```bash
mvn test
```

### Running with Different Profiles
```bash
# Development profile (default)
mvn spring-boot:run

# Production profile
mvn spring-boot:run -Dspring-boot.run.profiles=production
```

### Building JAR for Deployment
```bash
mvn clean package
java -jar target/tarantula-test-management-1.0.0.jar
```

## Configuration

### Application Properties
Key configuration options in `application.yml`:

- `server.port`: Application port (default: 8080)
- `spring.datasource.*`: Database configuration
- `spring.jpa.*`: JPA/Hibernate settings
- `spring.thymeleaf.*`: Template engine settings

### Security Configuration
- Default authentication uses in-memory users
- Production deployments should use database-backed authentication
- Role-based access control with ADMIN and USER roles

## Troubleshooting

### Common Issues

1. **Java Version Compatibility**
   - Ensure Java 11 is installed: `java -version`
   - Set JAVA_HOME to Java 11 installation

2. **Port Already in Use**
   - Change port in `application.yml`: `server.port: 8081`
   - Or kill the process using port 8080

3. **Database Connection Issues**
   - For H2: Ensure H2 console is enabled in application.yml
   - For MySQL: Verify connection parameters and database existence

4. **Build Issues**
   - Run `mvn clean` to clear build artifacts
   - Ensure Maven 3.6+ is installed

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## License

GNU General Public License v3.0 - same as the original Tarantula project.

## Acknowledgments

- Original Tarantula project: https://github.com/prove/tarantula
- Fork reference: https://github.com/sanket7783/tarantula
- Spring Boot community for excellent Java 11 support
- Thymeleaf and Bootstrap for UI components

## Support

For issues and questions:
1. Check the original Tarantula documentation
2. Review Spring Boot 2.7.x documentation
3. Verify Java 11 compatibility requirements
4. Open an issue in the project repository

---

**Java 11 LTS Compatibility Note**: This version is specifically designed for long-term support Java 11 deployments and enterprise environments that require LTS Java versions.
