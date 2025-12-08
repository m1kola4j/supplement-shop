package org.example.supplementshop.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import org.example.supplementshop.model.Order;
import org.example.supplementshop.model.OrderItem;
import org.example.supplementshop.model.User;
import org.example.supplementshop.service.OrderService;
import org.example.supplementshop.service.UserService;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Route("moje-zamowienia")
@PageTitle("Moje zamówienia - Supplement Shop")
@PermitAll
public class MyOrdersView extends VerticalLayout {

    private final OrderService orderService;
    private final UserService userService;
    private VerticalLayout detailsLayout;

    public MyOrdersView(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;

        setSizeFull();
        setPadding(true);

        add(new H1("Moje zamówienia"));

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<User> userOpt = userService.findByEmail(email);

        if (userOpt.isEmpty()) {
            add(new Paragraph("Błąd: użytkownik nie znaleziony"));
            return;
        }

        User user = userOpt.get();
        List<Order> orders = orderService.getOrdersByUser(user);

        if (orders.isEmpty()) {
            add(new Paragraph("Nie masz jeszcze żadnych zamówień."));
            Button shopButton = new Button("Przejdź do sklepu", e -> UI.getCurrent().navigate(""));
            shopButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            add(shopButton);
            return;
        }

        HorizontalLayout mainLayout = new HorizontalLayout();
        mainLayout.setSizeFull();

        VerticalLayout listLayout = new VerticalLayout();
        listLayout.setWidth("50%");
        listLayout.setPadding(false);

        Grid<Order> grid = new Grid<>(Order.class, false);
        grid.setItems(orders);
        grid.setHeight("400px");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

        grid.addColumn(order -> "#" + order.getId())
                .setHeader("Nr")
                .setWidth("80px")
                .setFlexGrow(0);

        grid.addColumn(order -> order.getOrderDate().format(formatter))
                .setHeader("Data")
                .setWidth("150px")
                .setFlexGrow(0);

        grid.addComponentColumn(order -> {
            Span status = new Span(OrderService.getStatusDisplayName(order.getStatus()));
            status.getStyle().set("padding", "4px 8px");
            status.getStyle().set("border-radius", "4px");
            status.getStyle().set("font-size", "12px");
            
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
        }).setHeader("Status").setWidth("120px").setFlexGrow(0);

        grid.addColumn(order -> order.getTotalPrice().setScale(2, RoundingMode.HALF_UP) + " zł")
                .setHeader("Kwota")
                .setWidth("100px")
                .setFlexGrow(0);

        grid.addSelectionListener(e -> e.getFirstSelectedItem().ifPresent(this::showOrderDetails));

        listLayout.add(grid);

        detailsLayout = new VerticalLayout();
        detailsLayout.setWidth("50%");
        detailsLayout.getStyle().set("background", "#f9f9f9");
        detailsLayout.getStyle().set("border-radius", "8px");
        detailsLayout.getStyle().set("padding", "20px");
        detailsLayout.add(new Paragraph("Wybierz zamówienie z listy, aby zobaczyć szczegóły."));

        mainLayout.add(listLayout, detailsLayout);
        add(mainLayout);

        Button backButton = new Button("Wróć do sklepu", e -> UI.getCurrent().navigate(""));
        backButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        add(backButton);
    }

    private void showOrderDetails(Order order) {
        detailsLayout.removeAll();

        detailsLayout.add(new H3("Zamówienie #" + order.getId()));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        detailsLayout.add(new Paragraph("Data: " + order.getOrderDate().format(formatter)));
        
        Span status = new Span("Status: " + OrderService.getStatusDisplayName(order.getStatus()));
        status.getStyle().set("font-weight", "bold");
        detailsLayout.add(status);

        detailsLayout.add(new H3("Produkty:"));
        for (OrderItem item : order.getItems()) {
            HorizontalLayout itemRow = new HorizontalLayout();
            itemRow.setWidthFull();
            itemRow.setJustifyContentMode(JustifyContentMode.BETWEEN);

            Span itemName = new Span(item.getProduct().getName() + " x" + item.getQuantity());
            Span itemPrice = new Span(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP) + " zł");

            itemRow.add(itemName, itemPrice);
            detailsLayout.add(itemRow);
        }

        HorizontalLayout totalRow = new HorizontalLayout();
        totalRow.setWidthFull();
        totalRow.setJustifyContentMode(JustifyContentMode.BETWEEN);
        totalRow.getStyle().set("border-top", "1px solid #ddd");
        totalRow.getStyle().set("padding-top", "10px");

        Span totalLabel = new Span("RAZEM:");
        totalLabel.getStyle().set("font-weight", "bold");
        Span totalPrice = new Span(order.getTotalPrice().setScale(2, RoundingMode.HALF_UP) + " zł");
        totalPrice.getStyle().set("font-weight", "bold");
        totalPrice.getStyle().set("color", "#2e7d32");

        totalRow.add(totalLabel, totalPrice);
        detailsLayout.add(totalRow);

        detailsLayout.add(new H3("Adres dostawy:"));
        detailsLayout.add(new Paragraph(order.getDeliveryFirstName() + " " + order.getDeliveryLastName()));
        detailsLayout.add(new Paragraph(order.getDeliveryStreet()));
        detailsLayout.add(new Paragraph(order.getDeliveryPostalCode() + " " + order.getDeliveryCity()));
        detailsLayout.add(new Paragraph("Tel: " + order.getDeliveryPhone()));

        if (order.getNotes() != null && !order.getNotes().isEmpty()) {
            detailsLayout.add(new H3("Uwagi:"));
            detailsLayout.add(new Paragraph(order.getNotes()));
        }

        String paymentDisplay = switch (order.getPaymentMethod()) {
            case "PRZELEW" -> "Przelew bankowy";
            case "PRZY_ODBIORZE" -> "Płatność przy odbiorze";
            case "BLIK" -> "BLIK";
            default -> order.getPaymentMethod();
        };
        detailsLayout.add(new Paragraph("Płatność: " + paymentDisplay));
    }
}
