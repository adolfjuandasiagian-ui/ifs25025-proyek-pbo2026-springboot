package com.cekdulu.framework.view;

import java.util.List;
import java.util.Locale;

import com.cekdulu.domain.entity.JenisPenipuan;
import com.cekdulu.domain.entity.KartuEdukasi;
import com.cekdulu.usecase.EdukasiUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.details.Details;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.html.UnorderedList;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "edukasi", layout = MainLayout.class)
@PageTitle("Edukasi | Cek Dulu")
public class EdukasiView extends MainContentLayout {
    private final List<KartuEdukasi> cards;
    private final TextField search = new TextField();
    private final Select<JenisPenipuan> categoryFilter = new Select<>();
    private final Span resultCount = new Span();
    private final VerticalLayout cardList = new VerticalLayout();

    public EdukasiView(EdukasiUseCase edukasiUseCase) {
        cards = edukasiUseCase.semua();

        setWidthFull();
        setPadding(true);
        setSpacing(true);
        addClassName("app-page");
        addClassName("education-page");

        search.setPlaceholder("Cari tips atau jenis penipuan...");
        search.setClearButtonVisible(true);
        search.setWidthFull();
        search.addClassName("education-search");

        categoryFilter.setLabel("Jenis modus");
        categoryFilter.setItems(JenisPenipuan.values());
        categoryFilter.setItemLabelGenerator(jenis -> jenis == null ? "Semua modus" : jenis.getLabel());
        categoryFilter.setEmptySelectionAllowed(true);
        categoryFilter.setEmptySelectionCaption("Semua modus");
        categoryFilter.setWidthFull();
        categoryFilter.addClassName("education-filter");

        HorizontalLayout filters = new HorizontalLayout(search, categoryFilter);
        filters.setWidthFull();
        filters.setAlignItems(Alignment.END);
        filters.addClassName("education-filters");

        resultCount.addClassName("education-result-count");
        cardList.setWidthFull();
        cardList.setPadding(false);
        cardList.setSpacing(true);
        cardList.addClassName("education-card-list");

        search.addValueChangeListener(event -> renderCards());
        categoryFilter.addValueChangeListener(event -> renderCards());

        add(
                new H2("Belajar mengenali penipuan"),
                new Paragraph("Pilih topik atau cari modus untuk menemukan tips yang kamu butuhkan."),
                filters,
                resultCount,
                cardList);
        renderCards();
    }

    private void renderCards() {
        String query = search.getValue().trim().toLowerCase(Locale.ROOT);
        JenisPenipuan selectedCategory = categoryFilter.getValue();
        List<KartuEdukasi> visibleCards = cards.stream()
                .filter(card -> selectedCategory == null
                        || card.getJenisPenipuan() == selectedCategory)
                .filter(card -> query.isEmpty()
                        || card.getJudul().toLowerCase(Locale.ROOT).contains(query)
                        || card.getJenisPenipuan().getLabel().toLowerCase(Locale.ROOT).contains(query)
                        || card.getIsi().toLowerCase(Locale.ROOT).contains(query))
                .toList();

        resultCount.setText(visibleCards.size() + " tips tersedia");
        cardList.removeAll();
        if (visibleCards.isEmpty()) {
            Paragraph emptyState = new Paragraph("Tidak ada tips yang cocok. Coba kata kunci atau jenis modus lain.");
            emptyState.addClassName("education-empty-state");
            cardList.add(emptyState);
            return;
        }

        visibleCards.forEach(card -> cardList.add(createCard(card)));
    }

    private Details createCard(KartuEdukasi card) {
        Div icon = new Div(categoryIcon(card.getJenisPenipuan()).create());
        icon.addClassName("education-card-icon");

        VerticalLayout summaryText = new VerticalLayout(
                new H3(card.getJudul()),
                new Span(card.getJenisPenipuan().getLabel()));
        summaryText.setPadding(false);
        summaryText.setSpacing(false);
        summaryText.addClassName("education-card-summary-text");

        HorizontalLayout summary = new HorizontalLayout(icon, summaryText);
        summary.setWidthFull();
        summary.setAlignItems(Alignment.CENTER);
        summary.addClassName("education-card-summary");

        Paragraph description = new Paragraph(card.getIsi());
        description.addClassName("education-card-description");

        UnorderedList tips = new UnorderedList();
        tips.addClassName("education-tips");
        preventionSteps(card.getJenisPenipuan())
                .forEach(step -> tips.add(new ListItem(step)));

        Button checkButton = new Button("Coba periksa pesan", VaadinIcon.SEARCH.create(),
                event -> UI.getCurrent().navigate("periksa"));
        checkButton.addClassName("primary-action");

        VerticalLayout content = new VerticalLayout(
                description,
                new H4("Langkah yang bisa dilakukan"),
                tips,
                checkButton);
        content.setPadding(false);
        content.setSpacing(true);
        content.addClassName("education-card-content");

        Details details = new Details();
        details.setSummary(summary);
        details.add(content);
        details.setWidthFull();
        details.addClassName("education-card");
        return details;
    }

    private VaadinIcon categoryIcon(JenisPenipuan category) {
        return switch (category) {
            case MENGAKU_KELUARGA -> VaadinIcon.USERS;
            case FILE_APK -> VaadinIcon.DOWNLOAD;
            case UNDIAN_PALSU -> VaadinIcon.GIFT;
            case PINJOL_ILEGAL -> VaadinIcon.CASH;
            case PHISHING -> VaadinIcon.SHIELD;
            case INVESTASI_BODONG -> VaadinIcon.TRENDING_UP;
            case LOWONGAN_PALSU -> VaadinIcon.BRIEFCASE;
            case BELANJA_PALSU -> VaadinIcon.CART;
            case LAINNYA -> VaadinIcon.WARNING;
        };
    }

    private List<String> preventionSteps(JenisPenipuan category) {
        return switch (category) {
            case MENGAKU_KELUARGA -> List.of(
                    "Hubungi orang tersebut lewat nomor yang sudah kamu simpan.",
                    "Pastikan identitasnya melalui panggilan suara atau video.",
                    "Jangan transfer sebelum permintaan dikonfirmasi.");
            case FILE_APK -> List.of(
                    "Jangan memasang file aplikasi yang dikirim lewat chat atau SMS.",
                    "Unduh aplikasi hanya dari toko aplikasi resmi.",
                    "Jika terlanjur memasang, putuskan koneksi dan minta bantuan untuk mengamankan akun.");
            case UNDIAN_PALSU -> List.of(
                    "Periksa pengumuman melalui situs atau akun resmi penyelenggara.",
                    "Jangan membayar biaya klaim ke rekening pribadi.",
                    "Jangan berikan OTP, PIN, atau kata sandi untuk menerima hadiah.");
            case PINJOL_ILEGAL -> List.of(
                    "Periksa legalitas penyedia melalui kanal resmi OJK.",
                    "Jangan berikan akses kontak, galeri, atau data sensitif tanpa alasan yang jelas.",
                    "Hindari membayar biaya awal ke rekening pribadi.");
            case PHISHING -> List.of(
                    "Jangan membuka tautan yang mendesak atau meminta data rahasia.",
                    "Periksa alamat situs dengan teliti dan kunjungi situs resmi secara langsung.",
                    "Jangan pernah membagikan OTP, PIN, atau kata sandi.");
            case INVESTASI_BODONG -> List.of(
                    "Periksa izin perusahaan melalui kanal resmi regulator.",
                    "Waspadai janji keuntungan tetap atau sangat tinggi.",
                    "Jangan transfer dana sebelum memahami risiko dan penerima pembayaran.");
            case LOWONGAN_PALSU -> List.of(
                    "Periksa lowongan di situs resmi perusahaan.",
                    "Waspadai permintaan biaya pendaftaran, pelatihan, atau seragam.",
                    "Jangan kirim data identitas sensitif sebelum memastikan perekrutnya.");
            case BELANJA_PALSU -> List.of(
                    "Periksa ulasan dan riwayat penjual.",
                    "Lakukan pembayaran melalui platform, bukan ke rekening pribadi di luar platform.",
                    "Simpan bukti transaksi dan percakapan.");
            case LAINNYA -> List.of(
                    "Jangan terburu-buru saat diminta mengirim uang atau data.",
                    "Konfirmasi melalui kontak resmi yang kamu cari sendiri.",
                    "Minta bantuan orang tepercaya jika masih ragu.");
        };
    }
}