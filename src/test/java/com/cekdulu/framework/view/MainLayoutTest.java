package com.cekdulu.framework.view;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.cekdulu.adapter.repository.InMemoryUserRepository;
import com.cekdulu.framework.auth.AuthSession;

class MainLayoutTest {
    @Test
    void layoutUnauthenticatedTidakMembangunNavbar() {
        MainLayout layout = new MainLayout(new AuthSession(new InMemoryUserRepository()));

        assertEquals(0, layout.getChildren().count());
    }
}
