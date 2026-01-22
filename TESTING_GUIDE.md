# Testing Guide

## Test Structure
```
src/test/java/
└── com.lms.lms/
    ├── BaseTest.java (Base test class)
    ├── controller/ (Integration tests)
    ├── service/ (Unit tests)
    ├── repository/ (Repository tests)
    └── util/ (Utility tests)
```

## Running Tests

### Run All Tests
```bash
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=AuthControllerIntegrationTest
```

### Run with Coverage
```bash
mvn test jacoco:report
```

## Test Categories

### Unit Tests
- Test individual components in isolation
- Fast execution
- Mock dependencies
- Examples: JwtServiceTest, FileValidationUtilTest

### Integration Tests
- Test multiple components together
- Use test database (H2)
- Test API endpoints
- Examples: AuthControllerIntegrationTest, CourseControllerIntegrationTest

### Repository Tests
- Test database operations
- Use H2 in-memory database
- Examples: UserRepositoryTest

## Test Database

Tests use H2 in-memory database:
- Created fresh for each test
- Auto-configured via `application-test.properties`
- Flyway disabled for tests

## Best Practices

1. ✅ Each test should be independent
2. ✅ Use `@BeforeEach` for test setup
3. ✅ Clean up data after tests
4. ✅ Use meaningful test names
5. ✅ Test both success and failure scenarios
6. ✅ Mock external dependencies
7. ✅ Aim for >80% code coverage

## Writing New Tests

### Unit Test Template
```java
@Test
void shouldDoSomething() {
    // Given
    String input = "test";
    
    // When
    String result = service.process(input);
    
    // Then
    assertEquals("expected", result);
}
```

### Integration Test Template
```java
@Test
void shouldCreateResource() throws Exception {
    mockMvc.perform(post("/api/resource")
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").exists());
}
```

## Test Coverage Goals

- Controllers: >80%
- Services: >85%
- Repositories: >70%
- Utilities: >90%

## Continuous Integration

Tests automatically run on:
- Every commit
- Pull requests
- Before deployment

## Troubleshooting

### Tests Fail Locally
1. Clean and rebuild: `mvn clean install`
2. Check H2 dependency is present
3. Verify test profile is active

### Random Test Failures
1. Check for shared state between tests
2. Ensure proper cleanup in `@BeforeEach`
3. Use `@Transactional` for database tests

### Slow Tests
1. Use `@MockBean` for external services
2. Minimize database operations
3. Use test slices (`@WebMvcTest`, `@DataJpaTest`)