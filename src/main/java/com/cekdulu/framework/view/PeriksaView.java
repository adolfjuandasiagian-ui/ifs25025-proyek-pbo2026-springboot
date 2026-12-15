package com.cekdulu.framework.view;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.cekdulu.domain.entity.HasilAnalisis;
import com.cekdulu.domain.entity.JenisInput;
import com.cekdulu.domain.entity.ModeTampilan;
import com.cekdulu.domain.entity.User;
import com.cekdulu.domain.exception.DomainException;
import com.cekdulu.framework.auth.AuthSession;
import com.cekdulu.usecase.PeriksaUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;

@Route(value = "periksa", layout = MainLayout.class)
@PageTitle("Periksa | Cek Dulu")
public class PeriksaView extends MainContentLayout {
    private static final Logger LOGGER = Logger.getLogger(PeriksaView.class.getName());

    public PeriksaView(PeriksaUseCase periksaUseCase, AuthSession authSession) {
        setWidthFull();
        setPadding(true);
        setSpacing(true);
        addClassName("app-page");
        addClassName("check-page");

        Select<JenisInput> jenis = new Select<>();
        jenis.setLabel("Jenis input");
        jenis.setItems(JenisInput.values());
        jenis.setItemLabelGenerator(JenisInput::getLabel);
        jenis.setValue(JenisInput.PESAN_TEKS);
        jenis.setWidthFull();

        TextArea isi = new TextArea("Isi yang ingin diperiksa");
        isi.setWidthFull();
        isi.setMinHeight("180px");
        isi.setMaxLength(10_000);
        isi.setRequired(true);
        isi.setPlaceholder("Tempel pesan, tautan, atau informasi yang ingin diperiksa...");

        Select<ModeTampilan> mode = new Select<>();
        mode.setLabel("Mode penjelasan");
        mode.setItems(ModeTampilan.values());
        mode.setItemLabelGenerator(ModeTampilan::getLabel);
        mode.setValue(ModeTampilan.SEDERHANA);
        mode.setWidthFull();

        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);
        progress.setWidthFull();
        progress.addClassName("check-progress");

        Button periksa = new Button("Periksa sekarang");
        periksa.addClickListener(event -> {
            User user = authSession.currentUser().orElse(null);
            if (user == null) {
                Notification.show("Sesi pengguna berakhir. Silakan masuk kembali.");
                UI.getCurrent().navigate("login");
                return;
            }

            UI ui = UI.getCurrent();
            periksa.setEnabled(false);
            progress.setVisible(true);
            CompletableFuture.supplyAsync(() -> periksaUseCase.periksa(
                    jenis.getValue(), isi.getValue(), mode.getValue(), user.getUsername()))
                    .whenComplete((hasil, failure) -> ui.access(() -> {
                        periksa.setEnabled(true);
                        progress.setVisible(false);
                        if (failure != null) {
                            Throwable cause = failure instanceof CompletionException
                                    && failure.getCause() != null
                                            ? failure.getCause()
                                            : failure;
                            if (cause instanceof DomainException
                                    || cause instanceof IllegalArgumentException) {
                                Notification.show(cause.getMessage());
                            } else {
                                LOGGER.log(Level.SEVERE, "Pemeriksaan pesan gagal", cause);
                                Notification.show("Pemeriksaan gagal. Silakan coba lagi.");
                            }
                            return;
                        }

                        VaadinSession.getCurrent().setAttribute(HasilAnalisis.class, hasil);
                        ui.navigate("hasil");
                    }));
        });
        periksa.addClassName("primary-action");

        HorizontalLayout options = new HorizontalLayout(jenis, mode);
        options.setWidthFull();
        options.addClassName("check-options");
        VerticalLayout form = new VerticalLayout(
                new H3("Konten yang ingin diperiksa"), isi, options, progress, periksa);
        form.setWidthFull();
        form.setPadding(true);
        form.addClassName("check-form-card");

        add(new H2("Periksa sesuatu yang mencurigakan"),
                new Paragraph("Tempel pesan atau tautan yang ingin diperiksa. Hindari mengirim data pribadi."),
                form);
    }
}
