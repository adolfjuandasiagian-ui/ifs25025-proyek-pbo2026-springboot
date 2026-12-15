package com.cekdulu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Push;
import com.vaadin.flow.server.AppShellSettings;
import com.vaadin.flow.theme.lumo.Lumo;

@SpringBootApplication
@Push
@StyleSheet(Lumo.STYLESHEET)
@StyleSheet("/styles.css")
public class CekDuluApplication implements AppShellConfigurator {

    @Override
    public void configurePage(AppShellSettings settings) {
        settings.addMetaTag(
                "description",
                "Cek Dulu membantu memeriksa pesan dan tautan mencurigakan agar kamu lebih aman di ruang digital.");
    }

    public static void main(String[] args) {
        DotEnv.load();
        SpringApplication.run(CekDuluApplication.class, args);
    }
}
