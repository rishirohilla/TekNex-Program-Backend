# What I Learned From This Assignment

## The Big Picture

Before this project, I knew Java basics. After building this, I finally understand how real backend systems are structured. It's not just about writing code that works - it's about organizing it so others (and future me) can understand it.

## Key Things I Learned

### 1. Clean Architecture Actually Makes Sense

At first, having separate folders for domain, application, and infrastructure felt like overkill. "Why not just put everything in one place?" I thought.

But when I needed to change how notifications work, I only touched one file. The rest of the system didn't care. That's when it clicked - separation of concerns isn't just a fancy term, it actually saves time.

### 2. Value Objects Are Powerful

Instead of passing raw strings for email, I created an Email class that validates itself:

```java
Email email = Email.of("test@example.com");  // Works
Email bad = Email.of("not-an-email");        // Throws exception
```

Now it's impossible to have an invalid email anywhere in the system. Simple idea, huge impact.

### 3. The Builder Pattern is Clean

Creating objects with many fields used to be messy:

```java
// Old way - confusing
new Lead("id", "dealer", "tenant", "site", "John", "Doe", ...);
```

With Builder pattern:

```java
// New way - readable
Lead.builder()
    .dealerId("dealer-1")
    .firstName("John")
    .lastName("Doe")
    .email(Email.of("john@example.com"))
    .build();
```

You can see exactly what each value means.

### 4. State Machines Prevent Bugs

Instead of just changing lead status to anything, I defined valid transitions:

- NEW can go to CONTACTED
- CONTACTED can go to QUALIFIED or LOST
- But you can't go from NEW directly to WON

This catches mistakes before they happen.

### 5. Testing Gives You Confidence

I used to write tests because I had to. Now I write them because they catch my mistakes before they become bugs. Having 115 tests meant I could refactor code without worrying about breaking something.

### 6. Interfaces (Ports) Allow Flexibility

The domain doesn't know about the database. It just knows there's a "LeadPersistencePort" interface. Today it's an in-memory store. Tomorrow it could be MongoDB or PostgreSQL - the domain code stays the same.

## Challenges I Faced

- **Understanding hexagonal architecture**: Took a while to understand why we need so many layers
- **State machine design**: Figuring out which transitions should be allowed
- **Scoring weights**: Balancing the weights so scores make sense
- **Multi-tenancy**: Making sure dealers can't see each other's data

## What Went Well

- Tests helped catch bugs early
- The architecture made changes easy
- Value objects simplified validation
- The scoring engine is flexible and extensible

## What I'd Do Differently Next Time

- Start with tests first (TDD approach)
- Draw the architecture diagram before coding
- Keep git commits smaller and more focused
- Add API documentation (Swagger/OpenAPI)

## Concepts I Now Understand

- Hexagonal Architecture (Ports & Adapters)
- Domain-Driven Design basics
- Value Objects vs Entities
- State Machine pattern
- Builder pattern
- Strategy pattern (for scoring rules)
- Dependency Injection (without relying on framework magic)

## Final Thoughts

This was harder than I expected, but totally worth it. I feel more confident about building backend systems now. The key takeaway: good architecture isn't about following rules - it's about making your future self's life easier.

