package com.cekdulu.framework.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.cekdulu.framework.auth.AuthSession;
import com.cekdulu.framework.view.auth.LoginView;
import com.cekdulu.framework.view.auth.RegisterView;
import com.cekdulu.usecase.AuthUseCase;
import com.github.mvysny.kaributesting.v10.MockVaadin;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;

class AuthViewsKaribuTest {
    @AfterEach
    void tearDown() {
        MockVaadin.tearDown();
    }

    @Test
    void loginViewExposesStableLoginFieldIds() {
        MockVaadin.setup();

        LoginView loginView = new LoginView(mock(AuthUseCase.class), mock(AuthSession.class));

        assertEquals("main", loginView.getElement().getAttribute("role"));
        assertTrue(componentsWithin(loginView)
                .filter(TextField.class::isInstance)
                .map(TextField.class::cast)
                .anyMatch(field -> field.getId().orElse("").equals("login-username")));
        assertTrue(componentsWithin(loginView)
                .filter(PasswordField.class::isInstance)
                .map(PasswordField.class::cast)
                .anyMatch(field -> field.getId().orElse("").equals("login-password")));
        assertTrue(componentsWithin(loginView)
                .filter(Button.class::isInstance)
                .map(Button.class::cast)
                .anyMatch(button -> button.getId().orElse("").equals("login-submit")));
    }

    @Test
    void registrationViewExposesMainLandmark() {
        MockVaadin.setup();

        RegisterView registerView = new RegisterView(mock(AuthUseCase.class), mock(AuthSession.class));

        assertEquals("main", registerView.getElement().getAttribute("role"));
    }

    private static Stream<Component> componentsWithin(Component parent) {
        return Stream.concat(
                Stream.of(parent),
                parent.getChildren().flatMap(AuthViewsKaribuTest::componentsWithin));
    }
}
