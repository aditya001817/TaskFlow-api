package com.taskflow.dto;

import com.taskflow.dto.request.LoginRequest;
import com.taskflow.dto.request.RegisterRequest;
import com.taskflow.dto.request.TaskRequest;
import com.taskflow.dto.request.UpdateTaskRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RequestValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void registerRequestAcceptsValidInput() {
        RegisterRequest request = registerRequest("Ada Lovelace", "ada@example.com", "secret1");

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void registerRequestRejectsBlankName() {
        RegisterRequest request = registerRequest(" ", "ada@example.com", "secret1");

        assertThat(validator.validate(request))
            .extracting(violation -> violation.getPropertyPath().toString())
            .contains("name");
    }

    @Test
    void registerRequestRejectsShortName() {
        RegisterRequest request = registerRequest("A", "ada@example.com", "secret1");

        assertThat(validator.validate(request))
            .extracting(violation -> violation.getPropertyPath().toString())
            .contains("name");
    }

    @Test
    void registerRequestRejectsInvalidEmail() {
        RegisterRequest request = registerRequest("Ada", "not-an-email", "secret1");

        assertThat(validator.validate(request))
            .extracting(violation -> violation.getPropertyPath().toString())
            .contains("email");
    }

    @Test
    void registerRequestRejectsPasswordWithoutDigit() {
        RegisterRequest request = registerRequest("Ada", "ada@example.com", "secret");

        assertThat(validator.validate(request))
            .extracting(violation -> violation.getPropertyPath().toString())
            .contains("password");
    }

    @Test
    void registerRequestRejectsShortPassword() {
        RegisterRequest request = registerRequest("Ada", "ada@example.com", "a1");

        assertThat(validator.validate(request))
            .extracting(violation -> violation.getPropertyPath().toString())
            .contains("password");
    }

    @Test
    void loginRequestAcceptsValidInput() {
        LoginRequest request = new LoginRequest();
        request.setEmail("ada@example.com");
        request.setPassword("secret");

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void loginRequestRejectsBlankEmailAndPassword() {
        LoginRequest request = new LoginRequest();
        request.setEmail("");
        request.setPassword(" ");

        assertThat(validator.validate(request))
            .extracting(violation -> violation.getPropertyPath().toString())
            .contains("email", "password");
    }

    @Test
    void taskRequestAcceptsValidInput() {
        TaskRequest request = new TaskRequest();
        request.setTitle("Write tests");
        request.setDescription("Create coverage");

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void taskRequestRejectsBlankTitle() {
        TaskRequest request = new TaskRequest();
        request.setTitle(" ");

        assertThat(validator.validate(request))
            .extracting(violation -> violation.getPropertyPath().toString())
            .contains("title");
    }

    @Test
    void taskRequestRejectsTooShortTitle() {
        TaskRequest request = new TaskRequest();
        request.setTitle("ab");

        assertThat(validator.validate(request))
            .extracting(violation -> violation.getPropertyPath().toString())
            .contains("title");
    }

    @Test
    void taskRequestRejectsTooLongDescription() {
        TaskRequest request = new TaskRequest();
        request.setTitle("Write tests");
        request.setDescription("x".repeat(501));

        assertThat(validator.validate(request))
            .extracting(violation -> violation.getPropertyPath().toString())
            .contains("description");
    }

    @Test
    void updateTaskRequestAcceptsEmptyPatch() {
        assertThat(validator.validate(new UpdateTaskRequest())).isEmpty();
    }

    @Test
    void updateTaskRequestRejectsTooShortTitle() {
        UpdateTaskRequest request = new UpdateTaskRequest();
        request.setTitle("ab");

        assertThat(validator.validate(request))
            .extracting(violation -> violation.getPropertyPath().toString())
            .contains("title");
    }

    private static RegisterRequest registerRequest(String name, String email, String password) {
        RegisterRequest request = new RegisterRequest();
        request.setName(name);
        request.setEmail(email);
        request.setPassword(password);
        return request;
    }
}
