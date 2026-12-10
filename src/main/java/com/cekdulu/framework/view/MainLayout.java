package com.cekdulu.framework.view;

import com.cekdulu.domain.entity.Role;
import com.cekdulu.domain.entity.User;
import com.cekdulu.framework.auth.AuthSession;
import com.cekdulu.framework.view.auth.LoginView;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.router.HighlightConditions;
import com.vaadin.flow.router.RouterLink;

/** Kerangka halaman setelah login. Sekaligus penjaga: tanpa sesi, diarahkan ke login. */
public class MainLayout extends AppLayout implements BeforeEnterObserver, AfterNavigationObserver {
    private final AuthSession authSession;

    public MainLayout(AuthSession authSession) {
        this.authSession = authSession;
        if (authSession.currentUser().isEmpty()) {
            return;
        }

        addClassName("app-shell");

        DrawerToggle drawerToggle = new DrawerToggle();
        drawerToggle.addClassName("app-drawer-toggle");
        drawerToggle.getElement().setAttribute("aria-label", "Buka navigasi");
        Span navbarTitle = new Span("Cek Dulu");
        navbarTitle.addClassName("app-navbar-title");
        addToNavbar(drawerToggle, navbarTitle);

        VerticalLayout sidebar = new VerticalLayout();
        sidebar.setSizeFull();
        sidebar.setPadding(false);
        sidebar.setSpacing(false);
        sidebar.addClassName("app-sidebar");

        Div brand = new Div();
        brand.addClassName("sidebar-brand");
        Span logo = new Span("CD");
        logo.addClassName("sidebar-logo");
        H1 brandName = new H1("Cek Dulu");
        brandName.addClassName("app-brand");
        brand.add(logo, brandName);

        VerticalLayout navigation = new VerticalLayout();
        navigation.setWidthFull();
        navigation.setPadding(false);
        navigation.setSpacing(false);
        navigation.addClassName("sidebar-navigation");
        navigation.add(
                sectionTitle("MENU UTAMA"),
                mainMenuLink("Beranda", VaadinIcon.HOME, HomeView.class),
                mainMenuLink("Periksa", VaadinIcon.SEARCH, PeriksaView.class),
                mainMenuLink("Riwayat", VaadinIcon.CLOCK, RiwayatView.class),
                mainMenuLink("Edukasi", VaadinIcon.BOOK, EdukasiView.class),
                sectionDivider(),
                sectionTitle("AKUN"),
                navLink("Notifikasi", VaadinIcon.BELL, NotifikasiView.class),
                navLink("Profil", VaadinIcon.USER, ProfilView.class));

        if (authSession.currentUser().map(User::getRole).orElse(null) == Role.ADMIN) {
            navigation.add(
                    sectionDivider(),
                    sectionTitle("ADMIN"),
                    navLink("Pengguna", VaadinIcon.USERS, AdminPenggunaView.class),
                    navLink("Pola", VaadinIcon.COGS, AdminPolaView.class));
        }

        Scroller navigationScroller = new Scroller(navigation);
        navigationScroller.setSizeFull();
        navigationScroller.addClassName("sidebar-scroller");

        Button logoutButton = new Button(
                "Keluar",
                VaadinIcon.SIGN_OUT.create(),
                event -> {
                    authSession.logout();
                    UI.getCurrent().navigate("login");
                });
        logoutButton.setWidthFull();
        logoutButton.addClassName("app-logout");

        sidebar.add(brand, navigationScroller, logoutButton);
        addToDrawer(sidebar);
        setDrawerOpened(true);
    }

    private Span sectionTitle(String title) {
        Span sectionTitle = new Span(title);
        sectionTitle.addClassName("sidebar-section-title");
        return sectionTitle;
    }

    private Div sectionDivider() {
        Div divider = new Div();
        divider.addClassName("sidebar-divider");
        return divider;
    }

    private RouterLink navLink(
            String label,
            VaadinIcon icon,
            Class<? extends Component> view) {
        RouterLink link = new RouterLink("", view);
        Span iconContainer = new Span(icon.create());
        iconContainer.addClassName("sidebar-link-icon");
        iconContainer.getElement().setAttribute("aria-hidden", "true");
        link.add(iconContainer, new Span(label));
        link.addClassName("sidebar-link");
        link.setHighlightCondition(HighlightConditions.sameLocation());
        return link;
    }

    private RouterLink mainMenuLink(
            String label,
            VaadinIcon icon,
            Class<? extends Component> view) {
        RouterLink link = navLink(label, icon, view);
        link.addClassName("main-menu-link");
        return link;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (authSession.currentUser().isEmpty()) {
            event.rerouteTo(LoginView.class);
        }
    }

    @Override
    public void afterNavigation(AfterNavigationEvent event) {
        if (authSession.currentUser().isPresent()) {
            getElement().executeJs("if (window.innerWidth > 800) this.drawerOpened = true;");
        }
    }
}
