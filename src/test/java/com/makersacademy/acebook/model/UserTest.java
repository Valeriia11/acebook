package com.makersacademy.acebook.model;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static java.lang.Boolean.TRUE;

class UserTest {

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
    }

    @Test
    void basicUserReturnsOnlyEnabledTrue() {
        User baseUser = new User();

        Assertions.assertTrue(baseUser.isEnabled());
    }

    @Test
    void userNameReturnsUserName() {
        String username = "Test123";

        User userWithName = new User(username);

        Assertions.assertEquals("Test123", userWithName.getUsername());
        Assertions.assertTrue(userWithName.isEnabled());
    }

    @Test
    void registrationConstructor() {
        String username = "Test321";
        String email = "test@test.com";
        String password = "P@55w0rd";
        boolean isTeam = TRUE;
        String firstName = "Test_First";
        String lastName = "Test_Last";
        String picture = "picture";

        User userWithName = new User(username, email, password, isTeam, firstName, lastName, picture);
        Assertions.assertEquals("Test321", userWithName.getUsername());
        Assertions.assertEquals("test@test.com", userWithName.getEmail());
        Assertions.assertEquals("P@55w0rd", userWithName.getPassword());
        Assertions.assertTrue(userWithName.isTeam());
        Assertions.assertEquals("Test_First", userWithName.getFirstName());
        Assertions.assertEquals("Test_Last", userWithName.getLastName());
        Assertions.assertEquals("picture", userWithName.getPicture());
    }
}
