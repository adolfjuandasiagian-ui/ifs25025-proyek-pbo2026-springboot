package com.cekdulu.framework.view;

import com.cekdulu.domain.entity.JenisPenipuan;
import com.cekdulu.domain.entity.PolaPenipuan;
import com.cekdulu.domain.entity.Role;
import com.cekdulu.domain.entity.User;
import com.cekdulu.domain.exception.DomainException;
import com.cekdulu.framework.auth.AuthSession;
import com.cekdulu.usecase.PolaUseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "admin/pola", layout = MainLayout.class)
@PageTitle("Pola penipuan | Cek Dulu")
public class AdminPolaView extends MainContentLayout implements BeforeEnterObserver {
    private final AuthSession authSession;
    private final PolaUseCase polaUseCase;
    private final Grid<PolaPenipuan> grid = new Grid<>(PolaPenipuan.class, false);

    public AdminPolaView(AuthSession authSession, PolaUseCase polaUseCase) {
        this.authSession = authSession;
        this.polaUseCase = polaUseCase;
        User admin = authSession.currentUser().orElseThrow();
        setWidthFull();
        setPadding(true);
        setSpacing(true);
        addClassName("app-page");
        addClassName("admin-pattern-page");

        Select<JenisPenipuan> jenis = new Select<>();
        jenis.setLabel("Jenis penipuan");
        jenis.setItems(JenisPenipuan.values());
        jenis.setItemLabelGenerator(JenisPenipuan::getLabel);
        jenis.setWidthFull();
        TextField kataKunci = new TextField("Kata kunci");
        kataKunci.setWidthFull();
        TextField deskripsi = new TextField("Alasan yang ditampilkan");
        deskripsi.setWidthFull();
        Button tambah = new Button("Tambah pola", event -> {
            try {
                polaUseCase.tambah(admin.getUsername(), jenis.getValue(),
                        kataKunci.getValue(), deskripsi.getValue());
                kataKunci.clear();
                deskripsi.clear();
                muat();
            } catch (DomainException exception) {
                Notification.show(exception.getMessage());
            }
        });
        tambah.addClassName("primary-action");
        HorizontalLayout form = new HorizontalLayout(jenis, kataKunci, deskripsi, tambah);
        form.setWidthFull();
        form.setAlignItems(HorizontalLayout.Alignment.END);
        form.addClassName("admin-pattern-form");
        grid.addClassName("app-data-grid");
        grid.setWidthFull();
        grid.addColumn(pola -> pola.getJenisPenipuan().getLabel()).setHeader("Kategori");
        grid.addColumn(PolaPenipuan::getKataKunci).setHeader("Kata kunci");
        grid.addColumn(PolaPenipuan::getDeskripsi).setHeader("Deskripsi");
        grid.addComponentColumn(pola -> new Button("Nonaktifkan", event -> {
            try {
                polaUseCase.hapus(admin.getUsername(), pola.getId());
                muat();
            } catch (DomainException exception) {
                Notification.show(exception.getMessage());
            }
        })).setHeader("Aksi");
        add(new H2("Kelola pola penipuan"),
                new Paragraph("Atur kata kunci yang dipakai pemeriksaan pesan."),
                form, grid);
        muat();
    }

    private void muat() { grid.setItems(polaUseCase.semuaAktif()); }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (authSession.currentUser().map(User::getRole).orElse(null) != Role.ADMIN) {
            event.rerouteTo("");
        }
    }
}
