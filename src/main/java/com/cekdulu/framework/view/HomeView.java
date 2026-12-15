package com.cekdulu.framework.view;

import com.cekdulu.domain.entity.User;
import com.cekdulu.domain.entity.RiwayatPeriksa;
import com.cekdulu.domain.entity.TingkatRisiko;
import com.cekdulu.framework.auth.AuthSession;
import com.cekdulu.usecase.RiwayatUseCase;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Beranda | Cek Dulu")
public class HomeView extends MainContentLayout {

    public HomeView(AuthSession authSession, RiwayatUseCase riwayatUseCase) {
        setWidthFull();
        setPadding(true);
        setSpacing(true);
        addClassName("app-page");
        addClassName("home-page");

        String nama = authSession.currentUser().map(User::getName).orElse("");
        Span eyebrow = new Span("RUANG AMAN DIGITAL");
        eyebrow.addClassName("home-eyebrow");
        H2 heading = new H2("Selamat datang, " + nama);
        Paragraph introduction = new Paragraph(
                "Periksa pesan, tautan, atau informasi mencurigakan sebelum mengambil tindakan.");
        Paragraph safetyTip = new Paragraph(
                "Jika berisiko, jangan klik tautan, kirim uang, atau bagikan kode OTP.");
        safetyTip.addClassName("safety-note");
        Button startChecking = new Button(
                "Mulai pemeriksaan", event -> UI.getCurrent().navigate("periksa"));
        startChecking.addClassName("primary-action");

        VerticalLayout welcomeCard = new VerticalLayout(
                eyebrow, heading, introduction, safetyTip, startChecking);
        welcomeCard.setPadding(true);
        welcomeCard.setSpacing(true);
        welcomeCard.addClassName("home-hero");

        HorizontalLayout steps = new HorizontalLayout(
                stepCard("01", "Masukkan pesan", "Tempel pesan atau informasi yang terasa mencurigakan."),
                stepCard("02", "Periksa risikonya", "Pemeriksa aturan dan AI membantu menilai tanda bahaya."),
                stepCard("03", "Tinjau hasil", "Baca indikator dan saran sebelum mengambil tindakan."));
        steps.setWidthFull();
        steps.addClassName("home-steps");

        HorizontalLayout riskLabels = new HorizontalLayout(
                riskLabel("Aman", "risk-safe"),
                riskLabel("Waspada", "risk-warning"),
                riskLabel("Bahaya", "risk-danger"));
        riskLabels.addClassName("risk-labels");

        VerticalLayout riskGuide = new VerticalLayout(
                new H3("Kenali label risiko"),
                new Paragraph("Gunakan hasil sebagai panduan, lalu pastikan informasi melalui kanal resmi."),
                riskLabels);
        riskGuide.setWidthFull();
        riskGuide.setPadding(true);
        riskGuide.addClassName("risk-guide");

        var currentUser = authSession.currentUser().orElse(null);
        var riwayat = currentUser == null
                ? java.util.List.<RiwayatPeriksa>of()
                : riwayatUseCase.milik(currentUser.getUsername());
        HorizontalLayout summary = new HorizontalLayout(
                summaryCard("Total pemeriksaan", riwayat.size(), "summary-total"),
                summaryCard("Aman", countRisk(riwayat, TingkatRisiko.AMAN), "summary-safe"),
                summaryCard("Waspada", countRisk(riwayat, TingkatRisiko.WASPADA), "summary-warning"),
                summaryCard("Bahaya", countRisk(riwayat, TingkatRisiko.BAHAYA), "summary-danger"));
        summary.setWidthFull();
        summary.addClassName("home-summary");

        add(welcomeCard, new H2("Ringkasan pemeriksaan"), summary,
                new H2("Cara menggunakan Cek Dulu"), steps, riskGuide);
    }

    private VerticalLayout stepCard(String number, String title, String description) {
        Span stepNumber = new Span(number);
        stepNumber.addClassName("home-step-number");
        VerticalLayout card = new VerticalLayout(stepNumber, new H3(title), new Paragraph(description));
        card.setWidthFull();
        card.setPadding(true);
        card.addClassName("home-step-card");
        return card;
    }

    private Span riskLabel(String label, String styleClass) {
        Span chip = new Span(label);
        chip.addClassName("risk-chip");
        chip.addClassName(styleClass);
        return chip;
    }

    private VerticalLayout summaryCard(String label, int value, String styleClass) {
        Span count = new Span(Integer.toString(value));
        count.addClassName("home-summary-value");
        Span title = new Span(label);
        title.addClassName("home-summary-label");
        VerticalLayout card = new VerticalLayout(count, title);
        card.setWidthFull();
        card.setPadding(true);
        card.addClassName("home-summary-card");
        card.addClassName(styleClass);
        return card;
    }

    private int countRisk(
            java.util.List<RiwayatPeriksa> riwayat,
            TingkatRisiko tingkatRisiko) {
        return (int) riwayat.stream()
                .filter(item -> item.getTingkatRisiko() == tingkatRisiko)
                .count();
    }
}
