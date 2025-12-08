package org.example.supplementshop.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import org.example.supplementshop.model.User;
import org.example.supplementshop.service.UserService;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Route("admin/uzytkownicy")
@PageTitle("Użytkownicy - Panel Admina")
@RolesAllowed("ADMIN")
public class AdminUsersView extends VerticalLayout {

    private final UserService userService;
    private Grid<User> grid;

    public AdminUsersView(UserService userService) {
        this.userService = userService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        // Header
        HorizontalLayout header = new HorizontalLayout();
        header.setWidthFull();
        header.setJustifyContentMode(JustifyContentMode.BETWEEN);
        header.setAlignItems(Alignment.CENTER);

        H1 title = new H1("Zarządzanie użytkownikami");

        Button backButton = new Button("Wróć", new Icon(VaadinIcon.ARROW_LEFT));
        backButton.addClickListener(e -> getUI().ifPresent(ui -> ui.navigate("admin")));

        header.add(title, backButton);
        add(header);

        createGrid();
        add(grid);

        refreshGrid();
    }

    private void createGrid() {
        grid = new Grid<>(User.class, false);
        grid.setHeight("500px");

        grid.addColumn(User::getId)
                .setHeader("ID")
                .setWidth("80px")
                .setFlexGrow(0);

        grid.addColumn(User::getEmail)
                .setHeader("Email")
                .setWidth("250px")
                .setFlexGrow(0);

        grid.addColumn(user -> user.getFirstName() + " " + user.getLastName())
                .setHeader("Imię i nazwisko")
                .setWidth("200px")
                .setFlexGrow(0);

        grid.addComponentColumn(user -> {
            Span role = new Span(user.getRole());
            role.getStyle().set("padding", "4px 12px");
            role.getStyle().set("border-radius", "12px");
            role.getStyle().set("font-size", "12px");
            role.getStyle().set("font-weight", "bold");

            if ("ADMIN".equals(user.getRole())) {
                role.getStyle().set("background", "#fff3e0");
                role.getStyle().set("color", "#f57c00");
            } else {
                role.getStyle().set("background", "#e3f2fd");
                role.getStyle().set("color", "#1976d2");
            }
            return role;
        }).setHeader("Rola").setWidth("100px").setFlexGrow(0);

        grid.addComponentColumn(user -> {
            Span status = new Span(user.isBlocked() ? "Zablokowany" : "Aktywny");
            status.getStyle().set("padding", "4px 12px");
            status.getStyle().set("border-radius", "12px");
            status.getStyle().set("font-size", "12px");

            if (user.isBlocked()) {
                status.getStyle().set("background", "#ffebee");
                status.getStyle().set("color", "#c62828");
            } else {
                status.getStyle().set("background", "#e8f5e9");
                status.getStyle().set("color", "#2e7d32");
            }
            return status;
        }).setHeader("Status").setWidth("120px").setFlexGrow(0);

        grid.addColumn(user -> {
            if (user.getCreatedAt() != null) {
                return user.getCreatedAt().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
            }
            return "-";
        }).setHeader("Data rejestracji").setWidth("150px").setFlexGrow(0);

        grid.addComponentColumn(user -> {
            HorizontalLayout actions = new HorizontalLayout();
            actions.setSpacing(true);

            Button detailsButton = new Button(new Icon(VaadinIcon.EYE));
            detailsButton.addThemeVariants(ButtonVariant.LUMO_SMALL);
            detailsButton.addClickListener(e -> showUserDetails(user));
            detailsButton.getElement().setAttribute("title", "Szczegóły");

            Button roleButton = new Button(new Icon(VaadinIcon.USER));
            roleButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_PRIMARY);
            roleButton.addClickListener(e -> showRoleDialog(user));
            roleButton.getElement().setAttribute("title", "Zmień rolę");

            Button blockButton = new Button(new Icon(user.isBlocked() ? VaadinIcon.UNLOCK : VaadinIcon.LOCK));
            blockButton.addThemeVariants(ButtonVariant.LUMO_SMALL, 
                    user.isBlocked() ? ButtonVariant.LUMO_SUCCESS : ButtonVariant.LUMO_ERROR);
            blockButton.addClickListener(e -> toggleBlock(user));
            blockButton.getElement().setAttribute("title", user.isBlocked() ? "Odblokuj" : "Zablokuj");

            actions.add(detailsButton, roleButton, blockButton);
            return actions;
        }).setHeader("Akcje").setWidth("150px").setFlexGrow(0);
    }

    private void refreshGrid() {
        List<User> users = userService.getAllUsers();
        grid.setItems(users);
    }

    private void showUserDetails(User user) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Szczegóły użytkownika #" + user.getId());
        dialog.setWidth("500px");

        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);

        content.add(new Paragraph("Email: " + user.getEmail()));
        content.add(new Paragraph("Imię: " + user.getFirstName()));
        content.add(new Paragraph("Nazwisko: " + user.getLastName()));
        content.add(new Paragraph("Rola: " + user.getRole()));
        content.add(new Paragraph("Status: " + (user.isBlocked() ? "Zablokowany" : "Aktywny")));
        
        if (user.getCreatedAt() != null) {
            content.add(new Paragraph("Data rejestracji: " + 
                    user.getCreatedAt().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))));
        }

        dialog.add(content);

        Button closeButton = new Button("Zamknij", e -> dialog.close());
        dialog.getFooter().add(closeButton);

        dialog.open();
    }

    private void showRoleDialog(User user) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Zmień rolę użytkownika");
        dialog.setWidth("400px");

        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);

        content.add(new Paragraph("Użytkownik: " + user.getEmail()));
        content.add(new Paragraph("Obecna rola: " + user.getRole()));

        ComboBox<String> roleSelect = new ComboBox<>("Nowa rola");
        roleSelect.setItems("USER", "ADMIN");
        roleSelect.setValue(user.getRole());
        roleSelect.setWidthFull();
        content.add(roleSelect);

        dialog.add(content);

        Button cancelButton = new Button("Anuluj", e -> dialog.close());
        Button saveButton = new Button("Zapisz", e -> {
            String newRole = roleSelect.getValue();
            if (newRole != null && !newRole.equals(user.getRole())) {
                userService.updateUserRole(user.getId(), newRole);
                refreshGrid();
                Notification.show("Rola zmieniona na: " + newRole, 3000, Notification.Position.BOTTOM_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            }
            dialog.close();
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        dialog.getFooter().add(cancelButton, saveButton);

        dialog.open();
    }

    private void toggleBlock(User user) {
        userService.toggleUserBlocked(user.getId());
        refreshGrid();
        
        String message = user.isBlocked() ? "Użytkownik odblokowany" : "Użytkownik zablokowany";
        Notification.show(message, 3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(user.isBlocked() ? NotificationVariant.LUMO_SUCCESS : NotificationVariant.LUMO_ERROR);
    }
}
