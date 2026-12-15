package com.cekdulu.framework.view;

import com.cekdulu.domain.entity.Notifikasi;
import com.cekdulu.domain.entity.User;
import com.cekdulu.domain.exception.DomainException;
import com.cekdulu.framework.auth.AuthSession;
import com.cekdulu.usecase.NotifikasiUseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "notifikasi", layout = MainLayout.class)
@PageTitle("Notifikasi | Cek Dulu")
public class NotifikasiView extends MainContentLayout {
    private final NotifikasiUseCase notifikasiUseCase;
    private final User user;

    public NotifikasiView(NotifikasiUseCase notifikasiUseCase, AuthSession authSession) {
        this.notifikasiUseCase = notifikasiUseCase;
        this.user = authSession.currentUser().orElseThrow();
        setWidthFull();
        setPadding(true);
        setSpacing(true);
        addClassName("app-page");
        addClassName("notification-page");
        muat();
    }

    private void muat() {
        removeAll();
        add(new H2("Notifikasi"));
        for (Notifikasi notifikasi : notifikasiUseCase.untukPengguna(user.getUsername())) {
            VerticalLayout card = new VerticalLayout(
                    new H3(notifikasi.getJudul()),
                    new Paragraph(notifikasi.getPesan()),
                    new Paragraph(notifikasi.getDibuatPada().toString()));
            card.setWidthFull();
            card.addClassName("notification-card");
            if (!notifikasi.isDibaca()) {
                card.add(new Button("Tandai dibaca", event -> tandai(notifikasi)));
            } else {
                card.add(new Paragraph("Sudah dibaca"));
            }
            add(card);
        }
    }

    private void tandai(Notifikasi notifikasi) {
        try {
            notifikasiUseCase.tandaiDibaca(user.getUsername(), notifikasi.getId());
            muat();
        } catch (DomainException exception) {
            Notification.show(exception.getMessage());
        }
    }
}
