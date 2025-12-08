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
import org.example.supplementshop.model.Order;
import org.example.supplementshop.model.OrderItem;
import org.example.supplementshop.service.OrderService;

import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Route("admin/zamowienia")
@PageTitle("Zamowienia - Panel Admina")
@RolesAllowed("ADMIN")
public class AdminOrdersView extends VerticalLayout {

    private final OrderService orderService;
    private Grid<Order> grid;
    private ComboBox<String> statusFilter;

    public AdminOrdersView(OrderService orderService) {
        this.orderService = orderService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        // Header
        HorizontalLayout header = new HorizontalLayout();
        header.setWidthFull();
        header.setJustifyContentMode(JustifyContentMode.BETWEEN);
        header.setAlignItems(Alignment.CENTER);

        H1 title = new H1("Zarzadzanie zamowieniami");

        Button backButton = new Button("Wroc", new Icon(VaadinIcon.ARROW_LEFT));
        backButton.addClickListener(e -> getUI().ifPresent(ui -> ui.navigate("admin")));

        header.add(title, backButton);
        add(header);

        // Filtry
        HorizontalLayout filtersLayout = new HorizontalLayout();
        filtersLayout.setAlignItems(Alignment.END);

        statusFilter = new ComboBox<>("Filtruj po statusie");
        statusFilter.setItems("WSZYSTKIE", "NOWE", "W_REALIZACJI", "WYSLANE", "DOSTARCZONE", "ANULOWANE");
        statusFilter.setValue("WSZYSTKIE");
        statusFilter.addValueChangeListener(e -> refreshGrid());

        Button refreshButton = new Button("Odswiez", new Icon(VaadinIcon.REFRESH));
        refreshButton.addClickListener(e -> refreshGrid());

        filtersLayout.add(statusFilter, refreshButton);
        add(filtersLayout);

        // Grid
        createGrid();
        add(grid);

        refreshGrid();
    }

    private void createGrid() {
        grid = new Grid<>(Order.class, false);
        grid.setHeight("500px");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

        grid.addColumn(order -> "#" + order.getId())
                .setHeader("Nr")
                .setWidth("80px")
                .setFlexGrow(0)
                .setSortable(true);

        grid.addColumn(order -> order.getOrderDate().format(formatter))
                .setHeader("Data")
                .setWidth("150px")
                .setFlexGrow(0)
                .setSortable(true);

        grid.addColumn(order -> order.getUser().getEmail())
                .setHeader("Klient")
                .setWidth("200px")
                .setFlexGrow(0);

        grid.addColumn(order -> order.getDeliveryFirstName() + " " + order.getDeliveryLastName())
                .setHeader("Odbiorca")
                .setWidth("150px")
                .setFlexGrow(0);

        grid.addColumn(order -> order.getDeliveryCity())
                .setHeader("Miasto")
                .setWidth("120px")
                .setFlexGrow(0);

        grid.addComponentColumn(order -> {
            Span status = new Span(OrderService.getStatusDisplayName(order.getStatus()));
            status.getStyle().set("padding", "4px 12px");
            status.getStyle().set("border-radius", "12px");
            status.getStyle().set("font-size", "12px");
            status.getStyle().set("font-weight", "bold");

            switch (order.getStatus()) {
                case "NOWE" -> {
                    status.getStyle().set("background", "#e3f2fd");
                    status.getStyle().set("color", "#1976d2");
                }
                case "W_REALIZACJI" -> {
                    status.getStyle().set("background", "#fff3e0");
                    status.getStyle().set("color", "#f57c00");
                }
                case "WYSLANE" -> {
                    status.getStyle().set("background", "#e8f5e9");
                    status.getStyle().set("color", "#388e3c");
                }
                case "DOSTARCZONE" -> {
                    status.getStyle().set("background", "#c8e6c9");
                    status.getStyle().set("color", "#2e7d32");
                }
                case "ANULOWANE" -> {
                    status.getStyle().set("background", "#ffebee");
                    status.getStyle().set("color", "#c62828");
                }
            }
            return status;
        }).setHeader("Status").setWidth("130px").setFlexGrow(0);

        grid.addColumn(order -> order.getTotalPrice().setScale(2, RoundingMode.HALF_UP) + " zl")
                .setHeader("Kwota")
                .setWidth("100px")
                .setFlexGrow(0);

        grid.addComponentColumn(order -> {
            HorizontalLayout actions = new HorizontalLayout();
            actions.setSpacing(true);

            Button detailsButton = new Button(new Icon(VaadinIcon.EYE));
            detailsButton.addThemeVariants(ButtonVariant.LUMO_SMALL);
            detailsButton.addClickListener(e -> showOrderDetails(order));
            detailsButton.getElement().setAttribute("title", "Szczegoly");

            Button statusButton = new Button(new Icon(VaadinIcon.EDIT));
            statusButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_PRIMARY);
            statusButton.addClickListener(e -> showStatusDialog(order));
            statusButton.getElement().setAttribute("title", "Zmien status");

            actions.add(detailsButton, statusButton);
            return actions;
        }).setHeader("Akcje").setWidth("120px").setFlexGrow(0);
    }

    private void refreshGrid() {
        List<Order> orders = orderService.getAllOrders();
        
        String filter = statusFilter.getValue();
        if (filter != null && !filter.equals("WSZYSTKIE")) {
            orders = orders.stream()
                    .filter(o -> o.getStatus().equals(filter))
                    .toList();
        }
        
        grid.setItems(orders);
    }

    private void showOrderDetails(Order order) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Zamowienie #" + order.getId());
        dialog.setWidth("600px");

        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

        content.add(new Paragraph("Data: " + order.getOrderDate().format(formatter)));
        content.add(new Paragraph("Status: " + OrderService.getStatusDisplayName(order.getStatus())));
        content.add(new Paragraph("Klient: " + order.getUser().getEmail()));

        content.add(new H3("Produkty:"));
        for (OrderItem item : order.getItems()) {
            HorizontalLayout itemRow = new HorizontalLayout();
            itemRow.setWidthFull();
            itemRow.setJustifyContentMode(JustifyContentMode.BETWEEN);

            Span itemName = new Span(item.getProduct().getName() + " x" + item.getQuantity());
            Span itemPrice = new Span(item.getPrice().multiply(java.math.BigDecimal.valueOf(item.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP) + " zl");

            itemRow.add(itemName, itemPrice);
            content.add(itemRow);
        }

        Paragraph total = new Paragraph("RAZEM: " + order.getTotalPrice().setScale(2, RoundingMode.HALF_UP) + " zl");
        total.getStyle().set("font-weight", "bold");
        total.getStyle().set("font-size", "1.2em");
        content.add(total);

        content.add(new H3("Adres dostawy:"));
        content.add(new Paragraph(order.getDeliveryFirstName() + " " + order.getDeliveryLastName()));
        content.add(new Paragraph(order.getDeliveryStreet()));
        content.add(new Paragraph(order.getDeliveryPostalCode() + " " + order.getDeliveryCity()));
        content.add(new Paragraph("Tel: " + order.getDeliveryPhone()));

        if (order.getNotes() != null && !order.getNotes().isEmpty()) {
            content.add(new H3("Uwagi:"));
            content.add(new Paragraph(order.getNotes()));
        }

        String paymentDisplay = switch (order.getPaymentMethod()) {
            case "PRZELEW" -> "Przelew bankowy";
            case "PRZY_ODBIORZE" -> "Platnosc przy odbiorze";
            case "BLIK" -> "BLIK";
            default -> order.getPaymentMethod();
        };
        content.add(new Paragraph("Platnosc: " + paymentDisplay));

        dialog.add(content);

        Button closeButton = new Button("Zamknij", e -> dialog.close());
        dialog.getFooter().add(closeButton);

        dialog.open();
    }

    private void showStatusDialog(Order order) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Zmien status zamowienia #" + order.getId());
        dialog.setWidth("400px");

        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);

        Paragraph currentStatus = new Paragraph("Obecny status: " + OrderService.getStatusDisplayName(order.getStatus()));
        currentStatus.getStyle().set("font-weight", "bold");
        content.add(currentStatus);

        ComboBox<String> statusSelect = new ComboBox<>("Nowy status");
        statusSelect.setItems("NOWE", "W_REALIZACJI", "WYSLANE", "DOSTARCZONE", "ANULOWANE");
        statusSelect.setItemLabelGenerator(OrderService::getStatusDisplayName);
        statusSelect.setValue(order.getStatus());
        statusSelect.setWidthFull();
        content.add(statusSelect);

        dialog.add(content);

        Button cancelButton = new Button("Anuluj", e -> dialog.close());
        Button saveButton = new Button("Zapisz", e -> {
            String newStatus = statusSelect.getValue();
            if (newStatus != null && !newStatus.equals(order.getStatus())) {
                orderService.updateOrderStatus(order.getId(), newStatus);
                refreshGrid();
                Notification.show("Status zmieniony na: " + OrderService.getStatusDisplayName(newStatus), 
                        3000, Notification.Position.BOTTOM_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            }
            dialog.close();
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        dialog.getFooter().add(cancelButton, saveButton);

        dialog.open();
    }
}

