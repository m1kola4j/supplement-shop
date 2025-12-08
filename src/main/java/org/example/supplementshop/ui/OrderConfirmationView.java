package org.example.supplementshop.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import org.example.supplementshop.model.Order;
import org.example.supplementshop.model.OrderItem;
import org.example.supplementshop.service.OrderService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Route("zamowienie-potwierdzone")
@PageTitle("Potwierdzenie zamówienia - Supplement Shop")
@PermitAll
public class OrderConfirmationView extends VerticalLayout implements HasUrlParameter<Long> {

    private final OrderService orderService;

    public OrderConfirmationView(OrderService orderService) {
        this.orderService = orderService;
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setPadding(true);
    }

    @Override
    public void setParameter(BeforeEvent event, Long orderId) {
        Optional<Order> orderOpt = orderService.getOrderById(orderId);
        
        if (orderOpt.isEmpty()) {
            add(new H1("Zamówienie nie znalezione"));
            return;
        }

        Order order = orderOpt.get();
        buildConfirmationView(order);
    }

    private void buildConfirmationView(Order order) {
        Icon checkIcon = new Icon(VaadinIcon.CHECK_CIRCLE);
        checkIcon.setSize("80px");
        checkIcon.setColor("#4caf50");
        add(checkIcon);

        H1 title = new H1("Dziękujemy za zamówienie!");
        title.getStyle().set("color", "#4caf50");
        add(title);

        Paragraph orderNumber = new Paragraph("Numer zamówienia: #" + order.getId());
        orderNumber.getStyle().set("font-size", "1.3em");
        orderNumber.getStyle().set("font-weight", "bold");
        add(orderNumber);

        VerticalLayout detailsLayout = new VerticalLayout();
        detailsLayout.setWidth("100%");
        detailsLayout.setMaxWidth("600px");
        detailsLayout.getStyle().set("background", "#f9f9f9");
        detailsLayout.getStyle().set("border-radius", "8px");
        detailsLayout.getStyle().set("padding", "20px");

        detailsLayout.add(new H3("Szczegóły zamówienia"));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        detailsLayout.add(new Paragraph("Data: " + order.getOrderDate().format(formatter)));
        detailsLayout.add(new Paragraph("Status: " + OrderService.getStatusDisplayName(order.getStatus())));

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
        totalRow.getStyle().set("margin-top", "10px");
        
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

        String paymentDisplay = switch (order.getPaymentMethod()) {
            case "PRZELEW" -> "Przelew bankowy";
            case "PRZY_ODBIORZE" -> "Płatność przy odbiorze";
            case "BLIK" -> "BLIK";
            default -> order.getPaymentMethod();
        };
        detailsLayout.add(new Paragraph("Płatność: " + paymentDisplay));

        add(detailsLayout);

        HorizontalLayout buttonsLayout = new HorizontalLayout();
        buttonsLayout.getStyle().set("margin-top", "20px");

        Button ordersButton = new Button("Moje zamówienia", e -> UI.getCurrent().navigate("moje-zamowienia"));
        ordersButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button shopButton = new Button("Kontynuuj zakupy", e -> UI.getCurrent().navigate(""));
        shopButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        buttonsLayout.add(ordersButton, shopButton);
        add(buttonsLayout);
    }
}
