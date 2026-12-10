package com.cekdulu.framework.view;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.cekdulu.framework.auth.AuthSession;
import com.cekdulu.framework.view.auth.LoginView;
import com.cekdulu.usecase.AuthUseCase;
import com.github.mvysny.kaributesting.v10.MockVaadin;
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

        assertTrue(loginView.getChildren()
                .filter(TextField.class::isInstance)
                .map(TextField.class::cast)
                .anyMatch(field -> field.getId().orElse("").equals("login-username")));
        assertTrue(loginView.getChildren()
                .filter(PasswordField.class::isInstance)
                .map(PasswordField.class::cast)
                .anyMatch(field -> field.getId().orElse("").equals("login-password")));
        assertTrue(loginView.getChildren()
                .filter(Button.class::isInstance)
                .map(Button.class::cast)
                .anyMatch(button -> button.getId().orElse("").equals("login-submit")));
    }
}
