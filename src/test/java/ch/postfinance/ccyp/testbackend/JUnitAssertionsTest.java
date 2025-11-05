package ch.postfinance.ccyp.testbackend;

import lombok.Builder;
import lombok.Data;
import lombok.Singular;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JUnitAssertionsTest {

    @Test
    @DisplayName("With JUnit Assertions")
    void withJUnitAssertions() {
        var person = Person.builder()
                .firstName("John")
                .lastName("Doe")
                .age(42)
                .child("Anna")
                .child("Bert")
                .child("Claudette")
                .build();


        assertEquals("John", person.getFirstName());
        assertEquals("Doe", person.getLastName());
        assertNotEquals(40, person.getAge());
        assertTrue(person.getAge() >= 0);
        assertTrue(person.getAge() < 100);
        assertFalse(person.getChildren().isEmpty());
        assertTrue(person.getChildren().contains("Anna"));
        assertTrue(person.getChildren().contains("Bert"));
        assertTrue(person.getChildren().contains("Claudette"));
    }


    @Data
    @Builder
    private static class Person {
        private String firstName;
        private String lastName;
        private int age;

        @Singular
        private List<String> children;
    }
}
