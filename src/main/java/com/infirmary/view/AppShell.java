package com.infirmary.view;

import com.infirmary.view.components.Dialogs;
import com.infirmary.view.components.Header;
import com.infirmary.view.components.Sidebar;
import com.infirmary.view.gateway.ClinicGateway;
import com.infirmary.view.screens.AppointmentManagementScreen;
import com.infirmary.view.screens.BaseScreen;
import com.infirmary.view.screens.DashboardScreen;
import com.infirmary.view.screens.DoctorRecordsScreen;
import com.infirmary.view.screens.PatientRecordsScreen;

import javafx.scene.layout.BorderPane;

/**
 * The main window after login: header on top, sidebar on the left, the current page in the middle.
 * A fresh page is built on every click, so the data shown is always up to date.
 */
public class AppShell extends BorderPane {
    private final ClinicGateway gateway;
    private final Sidebar sidebar;

    public AppShell(ClinicGateway gateway, String userName, Runnable onLogout) {
        this.gateway = gateway;
        getStyleClass().add("app-bg");
        setTop(new Header(userName));
        sidebar = new Sidebar(this::show, () -> {
            if (Dialogs.confirm(getScene() == null ? null : getScene().getWindow(), "Log out of MediQu?")) {
                onLogout.run();
            }
        });
        sidebar.getStyleClass().add("fancy-sidebar");
        setLeft(sidebar);
        show(Sidebar.Page.DASHBOARD);
    }

    public final void show(Sidebar.Page page) {
        BaseScreen screen;
        switch (page) {
            case PATIENTS:
                screen = new PatientRecordsScreen(gateway);
                break;
            case DOCTORS:
                screen = new DoctorRecordsScreen(gateway);
                break;
            case APPOINTMENTS:
                screen = new AppointmentManagementScreen(gateway);
                break;
            default:
                screen = new DashboardScreen(gateway);
                break;
        }
        sidebar.setActive(page);
        setCenter(screen);
    }
}
