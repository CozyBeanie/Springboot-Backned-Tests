package ch.postfinance.ccyp.testbackend;

import lombok.Builder;
import lombok.Data;
import lombok.Singular;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AssertJTest {

    @Test
    @DisplayName("With AssertJ Assertions")
    void withAssertJAssertions() {
        var person = Person.builder()
                .firstName("John")
                .lastName("Doe")
                .age(42)
                .child("Anna")
                .child("Bert")
                .child("Claudette")
                .build();

        assertThat(person.getFirstName()).isEqualTo("John");
        assertThat(person.getLastName()).isEqualTo("Doe");
        assertThat(person.getAge())
                .isNotEqualTo(40)
                .isGreaterThan(0)
                .isLessThan(100);
        assertThat(person.getChildren())
                .isNotEmpty()
                .containsExactlyInAnyOrder("Anna", "Bert", "Claudette");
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
