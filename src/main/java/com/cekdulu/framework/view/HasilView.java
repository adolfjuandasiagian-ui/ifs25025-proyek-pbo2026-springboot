package com.cekdulu.framework.view;

import com.cekdulu.domain.entity.HasilAnalisis;
import com.cekdulu.domain.entity.TingkatRisiko;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.UnorderedList;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;

@Route(value = "hasil", layout = MainLayout.class)
@PageTitle("Hasil | Cek Dulu")
public class HasilView extends MainContentLayout implements BeforeEnterObserver {
    public HasilView() {
        setWidthFull();
        setPadding(true);
        setSpacing(true);
        addClassName("app-page");
        addClassName("result-page");

        HasilAnalisis hasil = VaadinSession.getCurrent() == null
                ? null : VaadinSession.getCurrent().getAttribute(HasilAnalisis.class);
        if (hasil == null) {
            return;
        }
        String riskClass = switch (hasil.getTingkatRisiko()) {
            case AMAN -> "result-safe";
            case WASPADA -> "result-warning";
            case BAHAYA -> "result-danger";
        };
        addClassName(riskClass);

        H2 heading = new H2("Hasil: " + hasil.getTingkatRisiko().getLabel());
        heading.addClassName("result-heading");
        Paragraph score = new Paragraph("Skor risiko: " + Math.round(hasil.getSkor() * 100) + "%");
        score.addClassName("result-score");
        ProgressBar scoreBar = new ProgressBar();
        scoreBar.setMin(0);
        scoreBar.setMax(1);
        scoreBar.setValue(hasil.getSkor());
        scoreBar.addClassName("risk-score-meter");
        Paragraph explanation = new Paragraph(hasil.getPenjelasan());
        explanation.addClassName("result-explanation");
        VerticalLayout summary = new VerticalLayout(heading, score, scoreBar, explanation);
        summary.setPadding(true);
        summary.addClassName("result-summary");
        add(summary);
        if (!hasil.getIndikator().isEmpty()) {
            UnorderedList indicators = new UnorderedList();
            hasil.getIndikator().forEach(indicator -> indicators.add(new ListItem(indicator)));
            indicators.addClassName("result-list");
            add(new H2("Indikator"), indicators);
        }
        if (!hasil.getDataTerekstrak().isEmpty()) {
            UnorderedList extracted = new UnorderedList();
            hasil.getDataTerekstrak().forEach(value -> extracted.add(new ListItem(value)));
            extracted.addClassName("result-list");
            add(new H2("Data yang terdeteksi"), extracted);
        }
        if (hasil.getTingkatRisiko() == TingkatRisiko.BAHAYA) {
            Paragraph warning = new Paragraph(
                    "Jangan kirim uang, instal aplikasi, atau bagikan data rahasia.");
            warning.addClassName("result-warning-note");
            add(warning);
        }
        Button checkAnother = new Button("Periksa yang lain", event -> UI.getCurrent().navigate("periksa"));
        checkAnother.addClassName("primary-action");
        add(checkAnother);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (VaadinSession.getCurrent() == null
                || VaadinSession.getCurrent().getAttribute(HasilAnalisis.class) == null) {
            event.forwardTo(PeriksaView.class);
        }
    }
}
