package com.cekdulu.framework.view;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import com.cekdulu.domain.entity.RiwayatPeriksa;
import com.cekdulu.domain.entity.RingkasanPengguna;
import com.cekdulu.domain.entity.Role;
import com.cekdulu.domain.entity.User;
import com.cekdulu.framework.auth.AuthSession;
import com.cekdulu.usecase.AdminUseCase;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "admin/pengguna", layout = MainLayout.class)
@PageTitle("Pengguna | Cek Dulu")
public class AdminPenggunaView extends MainContentLayout implements BeforeEnterObserver {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
                    .withZone(ZoneId.systemDefault());

    private final AuthSession authSession;
    private final AdminUseCase adminUseCase;
    private final Grid<RingkasanPengguna> usersGrid = new Grid<>(RingkasanPengguna.class, false);
    private final Grid<RiwayatPeriksa> historyGrid = new Grid<>(RiwayatPeriksa.class, false);
    private final Paragraph historyHint = new Paragraph("Pilih pengguna untuk melihat riwayat pemeriksaannya.");

    public AdminPenggunaView(AuthSession authSession, AdminUseCase adminUseCase) {
        this.authSession = authSession;
        this.adminUseCase = adminUseCase;
        setWidthFull();
        setPadding(true);
        setSpacing(true);
        addClassName("app-page");
        addClassName("admin-users-page");

        usersGrid.setWidthFull();
        usersGrid.addClassName("app-data-grid");
        usersGrid.addColumn(RingkasanPengguna::nama).setHeader("Nama").setSortable(true);
        usersGrid.addColumn(RingkasanPengguna::username).setHeader("Username").setSortable(true);
        usersGrid.addColumn(user -> roleLabel(user.role())).setHeader("Peran").setSortable(true);
        usersGrid.asSingleSelect().addValueChangeListener(event -> {
            RingkasanPengguna user = event.getValue();
            if (user == null) {
                historyGrid.setItems(List.of());
                historyHint.setText("Pilih pengguna untuk melihat riwayat pemeriksaannya.");
            } else {
                showUserHistory(user.username());
            }
        });

        historyGrid.setWidthFull();
        historyGrid.addClassName("app-data-grid");
        historyGrid.addColumn(item -> DATE_FORMAT.format(item.getDibuatPada()))
                .setHeader("Waktu")
                .setSortable(true);
        historyGrid.addColumn(item -> item.getTingkatRisiko().getLabel())
                .setHeader("Risiko")
                .setSortable(true);
        historyGrid.addColumn(item -> Math.round(item.getSkor() * 100) + "%")
                .setHeader("Skor");
        historyGrid.addColumn(item -> truncate(item.getIsi()))
                .setHeader("Input yang diperiksa");

        add(
                new H2("Kelola pengguna"),
                new Paragraph("Pilih akun untuk melihat riwayat pemeriksaan. Data di bawah ini hanya untuk dibaca."),
                usersGrid,
                new H2("Riwayat pengguna"),
                historyHint,
                historyGrid);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User currentUser = authSession.currentUser().orElse(null);
        if (currentUser == null || currentUser.getRole() != Role.ADMIN) {
            event.rerouteTo("");
            return;
        }
        usersGrid.setItems(adminUseCase.pengguna(currentUser.getUsername()));
    }

    private void showUserHistory(String username) {
        User currentUser = authSession.currentUser().orElse(null);
        if (currentUser == null || currentUser.getRole() != Role.ADMIN) {
            historyGrid.setItems(List.of());
            return;
        }
        historyHint.setText("Riwayat pemeriksaan untuk @" + username);
        historyGrid.setItems(adminUseCase.riwayatPengguna(currentUser.getUsername(), username));
    }

    private String roleLabel(Role role) {
        return switch (role) {
            case ADMIN -> "Administrator";
            case USER -> "Pengguna";
            case PENDAMPING -> "Pendamping";
        };
    }

    private String truncate(String value) {
        return value.length() <= 120 ? value : value.substring(0, 117) + "...";
    }
}
