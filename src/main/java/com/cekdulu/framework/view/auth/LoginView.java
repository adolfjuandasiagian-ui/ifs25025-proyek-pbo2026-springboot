package com.cekdulu.framework.view.auth;

import com.cekdulu.domain.exception.DomainException;
import com.cekdulu.framework.auth.AuthSession;
import com.cekdulu.framework.view.MainContentLayout;
import com.cekdulu.usecase.AuthUseCase;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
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
public class LoginView extends MainContentLayout implements BeforeEnterObserver {
    private static final String REMEMBERED_USERNAME_KEY = "cekdulu.rememberedUsername";

    private final AuthUseCase authUseCase;
    private final AuthSession authSession;

    public LoginView(AuthUseCase authUseCase, AuthSession authSession) {
        this.authUseCase = authUseCase;
        this.authSession = authSession;

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        addClassName("login-page");

        Div loginShell = new Div();
        loginShell.addClassName("login-shell");

        Div brand = new Div();
        brand.addClassName("login-brand");
        Span brandMark = new Span("CD");
        brandMark.addClassName("login-brand-mark");
        Div brandText = new Div();
        brandText.addClassName("login-brand-text");
        brandText.add(new Span("Cek Dulu"), new Span("Teman aman di ruang digital"));
        brand.add(brandMark, brandText);

        Div loginGrid = new Div();
        loginGrid.addClassName("login-grid");

        Div welcomePanel = new Div();
        welcomePanel.addClassName("login-welcome-panel");
        Span welcomeEyebrow = new Span("RUANG DIGITAL LEBIH AMAN");
        welcomeEyebrow.addClassName("login-eyebrow");
        H1 welcomeTitle = new H1("Kenali risikonya.\nTetap tenang.");
        welcomeTitle.addClassName("login-welcome-title");
        Paragraph welcomeDescription = new Paragraph(
                "Periksa pesan dan tautan mencurigakan sebelum kamu mengambil langkah berikutnya.");
        welcomeDescription.addClassName("login-welcome-description");

        Div safetyArtwork = new Div();
        safetyArtwork.addClassName("login-safety-artwork");
        Div safetyOrbit = new Div();
        safetyOrbit.addClassName("login-safety-orbit");
        Div safetyCard = new Div();
        safetyCard.addClassName("login-safety-card");
        Span safetyCheck = new Span("✓");
        safetyCheck.addClassName("login-safety-check");
        safetyCheck.getElement().setAttribute("aria-hidden", "true");
        Span safetyStatus = new Span("Perlindungan aktif");
        safetyStatus.addClassName("login-safety-status");
        Span safetyDetail = new Span("Siap bantu cek pesanmu");
        safetyDetail.addClassName("login-safety-detail");
        safetyCard.add(safetyCheck, safetyStatus, safetyDetail);
        Div safetyNote = new Div();
        safetyNote.addClassName("login-safety-note");
        safetyNote.add(new Span("01"), new Span("Periksa dulu, baru percaya"));
        safetyArtwork.add(safetyOrbit, safetyCard, safetyNote);
        welcomePanel.add(welcomeEyebrow, welcomeTitle, welcomeDescription, safetyArtwork);

        Div loginPanel = new Div();
        loginPanel.addClassName("login-panel");
        H2 formTitle = new H2("Selamat datang kembali");
        formTitle.addClassName("login-form-title");
        Paragraph formDescription = new Paragraph("Masuk untuk melanjutkan perlindunganmu.");
        formDescription.addClassName("login-form-description");

        TextField usernameField = new TextField("Username");
        usernameField.setRequired(true);
        usernameField.setId("login-username");
        usernameField.setWidthFull();
        usernameField.addClassName("login-field");
        usernameField.setAutocomplete(Autocomplete.USERNAME);
        // Kirim nilai ke server setiap kali diketik, agar login lewat otomasi (klik tanpa blur) tetap terbaca.
        usernameField.setValueChangeMode(ValueChangeMode.EAGER);
        usernameField.getElement().setProperty("name", "username");

        PasswordField passwordField = new PasswordField("Password");
        passwordField.setRequired(true);
        passwordField.setId("login-password");
        passwordField.setWidthFull();
        passwordField.addClassName("login-field");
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
        loginButton.addClassName("login-submit");
        loginButton.setWidthFull();
        loginButton.addClickShortcut(Key.ENTER);
        loginButton.addClickListener(event ->
                login(usernameField.getValue(), passwordField.getValue(), rememberUsername.getValue()));

        Anchor registerLink = new Anchor("register", "Belum punya akun? Daftar");
        registerLink.addClassName("login-register-link");
        Paragraph rememberHint = new Paragraph(
                "Password dapat disimpan oleh password manager browser jika kamu menyetujuinya.");
        rememberHint.addClassName("login-remember-hint");

        loginPanel.add(
                formTitle,
                formDescription,
                usernameField,
                passwordField,
                rememberUsername,
                rememberHint,
                loginButton,
                registerLink);
        loginGrid.add(welcomePanel, loginPanel);
        loginShell.add(brand, loginGrid);
        add(loginShell);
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
