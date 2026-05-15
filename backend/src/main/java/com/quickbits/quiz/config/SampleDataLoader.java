package com.quickbits.quiz.config;

import com.quickbits.quiz.entity.Question;
import com.quickbits.quiz.repository.QuestionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SampleDataLoader {

    // loads sample questions on first run only (when DB is empty)
    @Bean
    CommandLineRunner loadSampleQuestions(QuestionRepository questionRepository) {
        return args -> {
            if (questionRepository.count() > 0) {
                return;
            }

            // ---------- JAVA (10 questions) ----------

            save(questionRepository,
                    "Which keyword is used to inherit a class in Java?",
                    "extends", "implements", "super", "inherits",
                    "A", "Java");

            save(questionRepository,
                    "What is the size of an int in Java?",
                    "2 bytes", "4 bytes", "8 bytes", "16 bytes",
                    "B", "Java");

            save(questionRepository,
                    "Which collection does NOT allow duplicate values?",
                    "ArrayList", "LinkedList", "HashSet", "Vector",
                    "C", "Java");

            save(questionRepository,
                    "What does the 'final' keyword do when applied to a variable?",
                    "Makes it static", "Prevents reassignment", "Makes it global", "Hides it from subclasses",
                    "B", "Java");

            save(questionRepository,
                    "Which method is the entry point of a Java program?",
                    "start()", "run()", "main()", "init()",
                    "C", "Java");

            save(questionRepository,
                    "What is the parent class of all classes in Java?",
                    "Base", "Root", "Object", "Super",
                    "C", "Java");

            save(questionRepository,
                    "Which of these is NOT a primitive data type in Java?",
                    "int", "boolean", "String", "char",
                    "C", "Java");

            save(questionRepository,
                    "What does JVM stand for?",
                    "Java Virtual Machine", "Java Variable Method", "Java Verified Module", "Java Version Manager",
                    "A", "Java");

            save(questionRepository,
                    "Which access modifier makes a member accessible only within its own class?",
                    "public", "protected", "default", "private",
                    "D", "Java");

            save(questionRepository,
                    "What is the output of: System.out.println(10 / 3) in Java?",
                    "3.33", "3", "4", "Compile error",
                    "B", "Java");


            // ---------- SQL (10 questions) ----------

            save(questionRepository,
                    "Which SQL clause is used to filter rows?",
                    "ORDER BY", "GROUP BY", "WHERE", "HAVING",
                    "C", "SQL");

            save(questionRepository,
                    "Which SQL command removes a table along with its structure?",
                    "DELETE", "TRUNCATE", "DROP", "REMOVE",
                    "C", "SQL");

            save(questionRepository,
                    "Which JOIN returns only matching rows from both tables?",
                    "LEFT JOIN", "RIGHT JOIN", "FULL JOIN", "INNER JOIN",
                    "D", "SQL");

            save(questionRepository,
                    "What is the default port for MySQL?",
                    "5432", "1521", "3306", "27017",
                    "C", "SQL");

            save(questionRepository,
                    "Which function returns the number of rows in a result set?",
                    "SUM()", "COUNT()", "TOTAL()", "SIZE()",
                    "B", "SQL");

            save(questionRepository,
                    "Which keyword removes duplicate rows from a SELECT result?",
                    "UNIQUE", "DISTINCT", "DIFFERENT", "FILTER",
                    "B", "SQL");

            save(questionRepository,
                    "What does PRIMARY KEY ensure in a table?",
                    "Values are sorted", "All values are null", "Each row is uniquely identified", "Column is indexed only",
                    "C", "SQL");

            save(questionRepository,
                    "Which SQL statement is used to update existing records?",
                    "MODIFY", "ALTER", "UPDATE", "CHANGE",
                    "C", "SQL");

            save(questionRepository,
                    "What does the HAVING clause do?",
                    "Filters rows before grouping", "Filters groups after GROUP BY", "Sorts result set", "Joins two tables",
                    "B", "SQL");

            save(questionRepository,
                    "Which SQL command is used to add a new row to a table?",
                    "ADD", "APPEND", "INSERT INTO", "PUT INTO",
                    "C", "SQL");


            // ---------- SPRING (10 questions) ----------

            save(questionRepository,
                    "Which annotation marks a class as a Spring REST controller?",
                    "@Controller", "@Service", "@RestController", "@Component",
                    "C", "Spring");

            save(questionRepository,
                    "What does @Autowired do in Spring?",
                    "Creates a new object manually", "Injects a dependency automatically", "Marks a class as a bean", "Starts the application",
                    "B", "Spring");

            save(questionRepository,
                    "Which annotation combines @Configuration, @EnableAutoConfiguration and @ComponentScan?",
                    "@SpringBootApplication", "@SpringApp", "@EnableSpring", "@BootConfig",
                    "A", "Spring");

            save(questionRepository,
                    "What is the default embedded server used by Spring Boot?",
                    "Jetty", "Undertow", "Netty", "Tomcat",
                    "D", "Spring");

            save(questionRepository,
                    "Which annotation maps HTTP GET requests to a method?",
                    "@PostMapping", "@RequestMapping", "@GetMapping", "@FetchMapping",
                    "C", "Spring");

            save(questionRepository,
                    "What is Spring Data JPA used for?",
                    "Writing HTML templates", "Connecting to message queues", "Simplifying database operations using JPA", "Managing security",
                    "C", "Spring");

            save(questionRepository,
                    "Which file is the default configuration file in Spring Boot?",
                    "config.xml", "application.properties", "spring.xml", "boot.properties",
                    "B", "Spring");

            save(questionRepository,
                    "What does @PathVariable do in Spring MVC?",
                    "Reads a query param", "Reads a value from the URL path", "Reads a request header", "Reads a cookie",
                    "B", "Spring");

            save(questionRepository,
                    "Which annotation is used to handle exceptions globally in Spring Boot?",
                    "@ExceptionHandler", "@ControllerAdvice", "@ErrorHandler", "@GlobalHandler",
                    "B", "Spring");

            save(questionRepository,
                    "What does spring.jpa.hibernate.ddl-auto=update do?",
                    "Drops the DB on startup", "Creates tables only if they don't exist", "Updates schema to match entities without dropping data", "Disables Hibernate",
                    "C", "Spring");


            // ---------- GENERAL (10 questions) ----------

            save(questionRepository,
                    "What does CPU stand for?",
                    "Central Processing Unit", "Computer Personal Unit", "Core Processing Utility", "Central Program Unit",
                    "A", "General");

            save(questionRepository,
                    "Which data structure works on LIFO principle?",
                    "Queue", "Stack", "Array", "LinkedList",
                    "B", "General");

            save(questionRepository,
                    "What does HTTP stand for?",
                    "HyperText Transfer Protocol", "High Text Transfer Process", "HyperText Transmission Protocol", "Hyper Transfer Text Protocol",
                    "A", "General");

            save(questionRepository,
                    "Which of these is a version control tool?",
                    "Docker", "Jenkins", "Git", "Maven",
                    "C", "General");

            save(questionRepository,
                    "What does RAM stand for?",
                    "Read Access Memory", "Random Access Memory", "Run Application Memory", "Rapid Access Module",
                    "B", "General");

            save(questionRepository,
                    "Which layer of the OSI model handles routing?",
                    "Data Link", "Transport", "Network", "Session",
                    "C", "General");

            save(questionRepository,
                    "What is the binary equivalent of decimal 10?",
                    "1010", "1001", "1100", "0101",
                    "A", "General");

            save(questionRepository,
                    "Which protocol is used to send emails?",
                    "FTP", "HTTP", "SMTP", "SSH",
                    "C", "General");

            save(questionRepository,
                    "What does API stand for?",
                    "Application Programming Interface", "Applied Program Integration", "Application Process Interface", "Automated Programming Interface",
                    "A", "General");

            save(questionRepository,
                    "Which sorting algorithm has the best average time complexity?",
                    "Bubble Sort", "Selection Sort", "Merge Sort", "Insertion Sort",
                    "C", "General");
        };
    }

    // small helper so we don't repeat new Question() 40 times
    private void save(QuestionRepository repo,
                      String text, String a, String b, String c, String d,
                      String correct, String category) {
        Question q = new Question();
        q.setQuestionText(text);
        q.setOptionA(a);
        q.setOptionB(b);
        q.setOptionC(c);
        q.setOptionD(d);
        q.setCorrectOption(correct);
        q.setCategory(category);
        q.setDifficulty("medium"); // keeping difficulty in DB but not using it in UI anymore
        repo.save(q);
    }
}
