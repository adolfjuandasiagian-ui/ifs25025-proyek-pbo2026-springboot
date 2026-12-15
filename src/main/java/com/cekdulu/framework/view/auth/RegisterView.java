package com.cekdulu.framework.view.auth;

import com.cekdulu.domain.entity.Role;
import com.cekdulu.domain.exception.DomainException;
import com.cekdulu.framework.auth.AuthSession;
import com.cekdulu.framework.view.MainContentLayout;
import com.cekdulu.usecase.AuthUseCase;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;

@Route("register")
@PageTitle("Daftar | Cek Dulu")
public class RegisterView extends MainContentLayout implements BeforeEnterObserver {
    private final AuthUseCase authUseCase;
    private final AuthSession authSession;

    public RegisterView(
            AuthUseCase authUseCase,
            AuthSession authSession) {
        this.authUseCase = authUseCase;
        this.authSession = authSession;

        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        TextField nameField = new TextField("Nama");
        nameField.setRequired(true);

        TextField usernameField = new TextField("Username");
        usernameField.setRequired(true);

        Select<Role> roleField = new Select<>();
        roleField.setLabel("Peran akun");
        roleField.setItems(Role.USER, Role.PENDAMPING);
        roleField.setItemLabelGenerator(role ->
                role == Role.PENDAMPING ? "Pendamping" : "Pengguna");
        roleField.setValue(Role.USER);

        PasswordField passwordField = new PasswordField("Password");
        passwordField.setRequired(true);

        PasswordField confirmPasswordField = new PasswordField("Konfirmasi password");
        confirmPasswordField.setRequired(true);

        Button registerButton = new Button("Daftar");
        registerButton.addClickListener(event -> register(
                nameField.getValue(),
                usernameField.getValue(),
                passwordField.getValue(),
                confirmPasswordField.getValue(),
                roleField.getValue()));

        Anchor loginLink = new Anchor("login", "Sudah punya akun? Masuk");

        add(
                new H1("Buat Akun Cek Dulu"),
                new Paragraph("Daftar untuk mulai memeriksa pesan yang mencurigakan."),
                nameField,
                usernameField,
                roleField,
                passwordField,
                confirmPasswordField,
                registerButton,
                loginLink);
    }

    private void register(
            String name,
            String username,
            String password,
            String confirmPassword,
            Role role) {
        if (!password.equals(confirmPassword)) {
            Notification.show("Konfirmasi password tidak cocok");
            return;
        }

        try {
            authUseCase.register(username, name, password, role);
            Notification.show("Akun berhasil dibuat. Silakan masuk.");
            UI.getCurrent().navigate("login");
        } catch (DomainException exception) {
            Notification.show(exception.getMessage());
        }
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (authSession.currentUser().isPresent()) {
            event.forwardTo("");
        }
    }
}