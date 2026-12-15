package com.cekdulu.framework.view;

import java.io.IOException;

import com.cekdulu.domain.entity.Role;
import com.cekdulu.domain.entity.User;
import com.cekdulu.domain.exception.DomainException;
import com.cekdulu.domain.repository.IProfilePhotoRepository;
import com.cekdulu.framework.auth.AuthSession;
import com.cekdulu.usecase.ProfilUseCase;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.InMemoryUploadHandler;
import com.vaadin.flow.server.streams.UploadHandler;

@Route(value = "profil", layout = MainLayout.class)
@PageTitle("Profil | Cek Dulu")
public class ProfilView extends MainContentLayout {
    public ProfilView(AuthSession authSession, ProfilUseCase profilUseCase) {
        setWidthFull();
        setPadding(true);
        setSpacing(true);
        addClassName("app-page");
        addClassName("profile-page");

        User user = authSession.currentUser()
                .orElseThrow(() -> new IllegalStateException("Sesi pengguna tidak ditemukan"));

        Div avatar = new Div(createAvatar(user));
        avatar.addClassName("profile-avatar-frame");

        H3 profileName = new H3(user.getName());
        VerticalLayout identity = new VerticalLayout(
                profileName,
                new Paragraph("@" + user.getUsername()));
        identity.setPadding(false);
        identity.setSpacing(false);
        identity.addClassName("profile-identity");

        HorizontalLayout header = new HorizontalLayout(avatar, identity);
        header.setAlignItems(HorizontalLayout.Alignment.CENTER);
        header.addClassName("profile-header");

        InMemoryUploadHandler uploadHandler = UploadHandler.inMemory((metadata, uploadedPhoto) -> {
            try {
                User updatedUser = profilUseCase.updateProfilePhoto(user.getId(), uploadedPhoto);
                avatar.removeAll();
                avatar.add(createAvatar(updatedUser));
                Notification.show("Foto profil berhasil diperbarui");
            } catch (IOException | DomainException exception) {
                Notification.show(exception.getMessage());
            }
        });
        uploadHandler.validateMetadata(event -> {
            if (event.getFileSize() > IProfilePhotoRepository.MAX_UPLOAD_BYTES) {
                event.reject("Ukuran foto maksimal 5 MB");
            } else if (!"image/png".equalsIgnoreCase(event.getContentType())
                    && !"image/jpeg".equalsIgnoreCase(event.getContentType())) {
                event.reject("Format foto harus PNG atau JPEG");
            }
        });
        uploadHandler.whenComplete(success -> {
            if (!success) {
                Notification.show("Unggah gagal. Gunakan gambar PNG/JPEG maksimal 5 MB.");
            }
        });

        Upload photoUpload = new Upload(uploadHandler);
        photoUpload.setAcceptedMimeTypes("image/png", "image/jpeg");
        photoUpload.setMaxFileSize(IProfilePhotoRepository.MAX_UPLOAD_BYTES);
        photoUpload.setMaxFiles(1);
        photoUpload.setUploadButton(new Button("Pilih foto"));
        photoUpload.addClassName("profile-photo-upload");

        VerticalLayout photoSection = new VerticalLayout(
                new H3("Foto profil"),
                new Paragraph("Pilih foto PNG atau JPEG, maksimal 5 MB."),
                photoUpload);
        photoSection.setPadding(false);
        photoSection.setSpacing(true);
        photoSection.addClassName("profile-photo-section");

        TextField nameField = new TextField("Nama");
        nameField.setValue(user.getName());
        nameField.setRequired(true);
        PasswordField newPasswordField = new PasswordField("Password baru");
        newPasswordField.setHelperText("Kosongkan jika tidak ingin mengganti password.");
        Button saveChanges = new Button("Simpan perubahan");
        Span nameDetail = new Span(user.getName());
        saveChanges.addClickListener(event -> {
            try {
                User updatedUser = profilUseCase.updateAccount(
                        user.getId(), nameField.getValue(), newPasswordField.getValue());
                profileName.setText(updatedUser.getName());
                nameDetail.setText(updatedUser.getName());
                nameField.setValue(updatedUser.getName());
                newPasswordField.clear();
                Notification.show("Profil berhasil diperbarui");
            } catch (DomainException exception) {
                Notification.show(exception.getMessage());
            }
        });
        VerticalLayout accountForm = new VerticalLayout(nameField, newPasswordField, saveChanges);
        accountForm.setPadding(false);
        accountForm.setWidthFull();
        accountForm.addClassName("profile-account-form");

        Div details = new Div(
                infoItem("Nama", nameDetail),
                infoItem("Username", user.getUsername()),
                infoItem("Peran akun", labelPeran(user.getRole())));
        details.addClassName("profile-details");

        VerticalLayout card = new VerticalLayout(
                header,
                photoSection,
                accountForm,
                new H3("Informasi akun"),
                details,
                new Paragraph("Kata sandi tidak ditampilkan di halaman profil."));
        card.setWidthFull();
        card.setPadding(true);
        card.addClassName("profile-card");

        add(new H2("Profil saya"), card);
    }

    private Component createAvatar(User user) {
        String photoPath = user.getProfilePhotoPath();
        if (photoPath != null && photoPath.matches("user-[1-9][0-9]*\\.png")) {
            Image image = new Image("/uploads/" + photoPath, "Foto profil " + user.getName());
            image.addClassName("profile-avatar-image");
            return image;
        }

        Span initials = new Span(user.getName().substring(0, 1).toUpperCase());
        initials.addClassName("profile-avatar");
        Div fallbackAvatar = new Div(initials);
        fallbackAvatar.addClassName("profile-avatar-fallback");
        return fallbackAvatar;
    }

    private Div infoItem(String label, String value) {
        return infoItem(label, new Span(value));
    }

    private Div infoItem(String label, Span valueText) {
        Span labelText = new Span(label);
        labelText.addClassName("profile-label");
        valueText.addClassName("profile-value");

        Div item = new Div(labelText, valueText);
        item.addClassName("profile-info-item");
        return item;
    }

    private String labelPeran(Role role) {
        return switch (role) {
            case USER -> "Pengguna";
            case PENDAMPING -> "Pendamping";
            case ADMIN -> "Administrator";
        };
    }
}
