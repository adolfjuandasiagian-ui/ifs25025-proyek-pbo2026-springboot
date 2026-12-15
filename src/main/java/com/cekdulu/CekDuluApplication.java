package com.cekdulu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Inline;
import com.vaadin.flow.server.AppShellSettings;
import com.vaadin.flow.theme.lumo.Lumo;

@SpringBootApplication
@StyleSheet(Lumo.STYLESHEET)
@StyleSheet("/styles.css")
public class CekDuluApplication implements AppShellConfigurator {

    @Override
    public void configurePage(AppShellSettings settings) {
        settings.addMetaTag(
                "description",
                "Cek Dulu membantu memeriksa pesan dan tautan mencurigakan agar kamu lebih aman di ruang digital.");
        settings.addInlineWithContents(
                Inline.Position.PREPEND,
                """
                document.documentElement.lang = 'id';
                const connectionIndicatorObserver = new MutationObserver(() => {
                    const indicator = document.querySelector('vaadin-connection-indicator');
                    if (!indicator) return;
                    indicator.setAttribute('role', 'region');
                    indicator.setAttribute('aria-label', 'Status koneksi');
                    indicator.setAttribute('aria-live', 'polite');
                    connectionIndicatorObserver.disconnect();
                });
                connectionIndicatorObserver.observe(document.documentElement, {
                    childList: true,
                    subtree: true
                });
                """,
                Inline.Wrapping.JAVASCRIPT);
    }

    public static void main(String[] args) {
        DotEnv.load();
        SpringApplication.run(CekDuluApplication.class, args);
    }
}
