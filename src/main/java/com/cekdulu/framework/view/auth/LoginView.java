package com.cekdulu.framework.view.auth;

import com.cekdulu.domain.exception.DomainException;
import com.cekdulu.framework.auth.AuthSession;
import com.cekdulu.usecase.AuthUseCase;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.Autocomplete;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route("login")
@PageTitle("Masuk | Cek Dulu")
public class LoginView extends VerticalLayout implements BeforeEnterObserver {
    private static final String REMEMBERED_USERNAME_KEY = "cekdulu.rememberedUsername";

    private final AuthUseCase authUseCase;
    private final AuthSession authSession;

    public LoginView(AuthUseCase authUseCase, AuthSession authSession) {
        this.authUseCase = authUseCase;
        this.authSession = authSession;

        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        addClassName("login-page");

        TextField usernameField = new TextField("Username");
        usernameField.setRequired(true);
        usernameField.setId("login-username");
        usernameField.setAutocomplete(Autocomplete.USERNAME);
        // Kirim nilai ke server setiap kali diketik, agar login lewat otomasi (klik tanpa blur) tetap terbaca.
        usernameField.setValueChangeMode(ValueChangeMode.EAGER);
        usernameField.getElement().setProperty("name", "username");

        PasswordField passwordField = new PasswordField("Password");
        passwordField.setRequired(true);
        passwordField.setId("login-password");
        passwordField.setAutocomplete(Autocomplete.CURRENT_PASSWORD);
        passwordField.setValueChangeMode(ValueChangeMode.EAGER);
        passwordField.getElement().setProperty("name", "password");

        Checkbox rememberUsername = new Checkbox("Ingat username di perangkat ini");
        rememberUsername.addClassName("login-remember-option");
        rememberUsername.addValueChangeListener(event -> {
            if (!event.getValue()) {
                clearRememberedUsername();
            }
        });
        UI.getCurrent().getPage()
                .executeJs("return window.localStorage.getItem($0)", REMEMBERED_USERNAME_KEY)
                .then(String.class, savedUsername -> {
                    if (savedUsername != null && !savedUsername.isBlank()
                            && usernameField.getValue().isBlank()) {
                        usernameField.setValue(savedUsername);
                        rememberUsername.setValue(true);
                    }
                });

        Button loginButton = new Button("Masuk");
        loginButton.setId("login-submit");
        loginButton.addClickShortcut(Key.ENTER);
        loginButton.addClickListener(event ->
                login(usernameField.getValue(), passwordField.getValue(), rememberUsername.getValue()));

        Anchor registerLink = new Anchor("register", "Belum punya akun? Daftar");
        Paragraph rememberHint = new Paragraph(
                "Password dapat disimpan oleh password manager browser jika kamu menyetujuinya.");
        rememberHint.addClassName("login-remember-hint");

        add(
                new H1("Cek Dulu"),
                new Paragraph("Masuk untuk memeriksa pesan yang mencurigakan."),
                usernameField,
                passwordField,
                rememberUsername,
                rememberHint,
                loginButton,
                registerLink);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (authSession.currentUser().isPresent()) {
            event.forwardTo("");
        }
    }

    private void login(String username, String password, boolean rememberUsername) {
        try {
            authSession.login(authUseCase.login(username, password));
            if (rememberUsername) {
                UI.getCurrent().getPage().executeJs(
                        "window.localStorage.setItem($0, $1)",
                        REMEMBERED_USERNAME_KEY,
                        username.trim());
            }
            UI.getCurrent().navigate("");
        } catch (DomainException exception) {
            Notification.show(exception.getMessage());
        }
    }

    private void clearRememberedUsername() {
        UI.getCurrent().getPage().executeJs(
                "window.localStorage.removeItem($0)", REMEMBERED_USERNAME_KEY);
    }
}
