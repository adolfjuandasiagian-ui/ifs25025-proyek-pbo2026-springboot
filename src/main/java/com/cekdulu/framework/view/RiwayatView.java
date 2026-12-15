package com.cekdulu.framework.view;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.cekdulu.domain.entity.RiwayatPeriksa;
import com.cekdulu.domain.entity.TingkatRisiko;
import com.cekdulu.domain.entity.User;
import com.cekdulu.domain.exception.DomainException;
import com.cekdulu.framework.auth.AuthSession;
import com.cekdulu.usecase.RiwayatUseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.UnorderedList;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "riwayat", layout = MainLayout.class)
@PageTitle("Riwayat | Cek Dulu")
public class RiwayatView extends MainContentLayout {
    private static final DateTimeFormatter FORMAT_WAKTU =
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
                    .withZone(ZoneId.systemDefault());

    private final Grid<RiwayatPeriksa> grid = new Grid<>(RiwayatPeriksa.class, false);
    private final RiwayatUseCase riwayatUseCase;
    private final User user;
    private final TextField search = new TextField("Cari riwayat");
    private final Select<TingkatRisiko> riskFilter = new Select<>();
    private final Paragraph emptyState = new Paragraph(
            "Belum ada riwayat pemeriksaan. Hasil pemeriksaan yang berhasil akan muncul di sini.");
    private List<RiwayatPeriksa> allHistory = List.of();

    public RiwayatView(RiwayatUseCase riwayatUseCase, AuthSession authSession) {
        this.riwayatUseCase = riwayatUseCase;
        this.user = authSession.currentUser().orElseThrow();
        setWidthFull();
        setPadding(true);
        setSpacing(true);
        addClassName("app-page");
        addClassName("history-page");
        grid.addClassName("app-data-grid");
        grid.setWidthFull();
        emptyState.addClassName("history-empty-state");
        grid.addColumn(riwayat -> FORMAT_WAKTU.format(riwayat.getDibuatPada()))
                .setHeader("Waktu")
                .setSortable(true);
        grid.addColumn(riwayat -> riwayat.getJenis().getLabel()).setHeader("Jenis");
        grid.addColumn(RiwayatPeriksa::getIsi).setHeader("Input").setSortable(true);
        grid.addColumn(riwayat -> riwayat.getTingkatRisiko().getLabel())
                .setHeader("Risiko")
                .setSortable(true);
        grid.addColumn(riwayat -> Math.round(riwayat.getSkor() * 100) + "%").setHeader("Skor");
        grid.addComponentColumn(riwayat -> {
            Button detail = new Button("Lihat hasil", event -> tampilkanHasil(riwayat));
            detail.addClassName("history-detail-button");
            return detail;
        }).setHeader("Hasil");
        grid.addComponentColumn(riwayat -> new Button("Hapus", event -> hapus(riwayat)))
                .setHeader("Aksi");
        search.setPlaceholder("Cari teks atau jenis pemeriksaan");
        search.setClearButtonVisible(true);
        search.setWidthFull();
        riskFilter.setLabel("Tingkat risiko");
        riskFilter.setItems(TingkatRisiko.values());
        riskFilter.setItemLabelGenerator(risiko -> risiko == null ? "Semua risiko" : risiko.getLabel());
        riskFilter.setEmptySelectionAllowed(true);
        riskFilter.setEmptySelectionCaption("Semua risiko");
        riskFilter.setWidthFull();
        HorizontalLayout filters = new HorizontalLayout(search, riskFilter);
        filters.setWidthFull();
        filters.addClassName("history-filters");
        search.addValueChangeListener(event -> tampilkanRiwayat());
        riskFilter.addValueChangeListener(event -> tampilkanRiwayat());

        add(new H2("Riwayat pemeriksaan"), filters, emptyState, grid);
        muat();
    }

    private void tampilkanHasil(RiwayatPeriksa riwayat) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Detail hasil pemeriksaan");
        dialog.setCloseOnEsc(true);
        dialog.setCloseOnOutsideClick(true);

        VerticalLayout detail = new VerticalLayout();
        detail.setPadding(false);
        detail.setSpacing(true);
        detail.addClassName("history-result-detail");

        Paragraph risk = new Paragraph("Tingkat risiko: " + riwayat.getTingkatRisiko().getLabel());
        risk.addClassName("history-detail-risk");
        risk.addClassName(switch (riwayat.getTingkatRisiko()) {
            case AMAN -> "result-safe";
            case WASPADA -> "result-warning";
            case BAHAYA -> "result-danger";
        });

        Paragraph score = new Paragraph("Skor risiko: " + Math.round(riwayat.getSkor() * 100) + "%");
        score.addClassName("result-score");
        Paragraph time = new Paragraph("Waktu: " + FORMAT_WAKTU.format(riwayat.getDibuatPada()));
        Paragraph type = new Paragraph("Jenis pemeriksaan: " + riwayat.getJenis().getLabel());
        Paragraph input = new Paragraph(riwayat.getIsi());
        input.addClassName("history-detail-input");
        Paragraph explanation = new Paragraph(riwayat.getPenjelasan());
        explanation.addClassName("result-explanation");

        detail.add(risk, score, time, type, new H3("Input yang diperiksa"), input,
                new H3("Penjelasan hasil"), explanation);
        List<String> indicatorsList = riwayat.getIndikator();
        if (!indicatorsList.isEmpty()) {
            UnorderedList indicators = new UnorderedList();
            indicatorsList.forEach(indicator -> indicators.add(new ListItem(indicator)));
            indicators.addClassName("result-list");
            detail.add(new H3("Indikator"), indicators);
        }

        Button close = new Button("Tutup", event -> dialog.close());
        dialog.add(detail);
        dialog.getFooter().add(close);
        dialog.open();
    }

    private void hapus(RiwayatPeriksa riwayat) {
        try {
            riwayatUseCase.hapus(user.getUsername(), riwayat.getId());
            muat();
        } catch (DomainException exception) {
            Notification.show(exception.getMessage());
        }
    }

    private void muat() {
        allHistory = new ArrayList<>(riwayatUseCase.milik(user.getUsername()));
        tampilkanRiwayat();
    }

    private void tampilkanRiwayat() {
        String query = search.getValue() == null
                ? ""
                : search.getValue().trim().toLowerCase(Locale.ROOT);
        TingkatRisiko selectedRisk = riskFilter.getValue();
        List<RiwayatPeriksa> visibleHistory = allHistory.stream()
                .filter(item -> selectedRisk == null || item.getTingkatRisiko() == selectedRisk)
                .filter(item -> query.isEmpty()
                        || item.getIsi().toLowerCase(Locale.ROOT).contains(query)
                        || item.getJenis().getLabel().toLowerCase(Locale.ROOT).contains(query))
                .toList();
        grid.setItems(visibleHistory);
        emptyState.setVisible(visibleHistory.isEmpty());
    }
}