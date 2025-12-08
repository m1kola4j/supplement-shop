package org.example.supplementshop.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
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
import jakarta.annotation.security.PermitAll;
import org.example.supplementshop.model.Product;
import org.example.supplementshop.service.CartService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

/**
 * Widok koszyka zakupowego.
 * Dostepny tylko dla zalogowanych uzytkownikow.
 */
@Route("koszyk")
@PageTitle("Koszyk - Supplement Shop")
@PermitAll
public class CartView extends VerticalLayout {

    private final CartService cartService;
    private VerticalLayout cartItemsLayout;
    private Span totalPriceSpan;

    public CartView(CartService cartService) {
        this.cartService = cartService;

        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.START);
        setPadding(true);

        add(new H1("Twoj koszyk"));

        cartItemsLayout = new VerticalLayout();
        cartItemsLayout.setWidth("80%");
        cartItemsLayout.setMaxWidth("900px");
        cartItemsLayout.setSpacing(true);
        cartItemsLayout.setPadding(false);
        add(cartItemsLayout);

        totalPriceSpan = new Span();
        totalPriceSpan.getStyle().set("font-size", "1.5em");
        totalPriceSpan.getStyle().set("font-weight", "bold");
        totalPriceSpan.getStyle().set("margin-top", "20px");
        add(totalPriceSpan);

        HorizontalLayout buttonsLayout = new HorizontalLayout();
        buttonsLayout.setSpacing(true);
        buttonsLayout.getStyle().set("margin-top", "30px");

        Button continueShoppingButton = new Button("Kontynuuj zakupy", e -> 
            UI.getCurrent().navigate(MainView.class));
        continueShoppingButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        Button checkoutButton = new Button("Zloz zamowienie", e -> {
            if (cartService.isEmpty()) {
                Notification.show("Koszyk jest pusty!", 3000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            } else {
                // Przekieruj do strony zamowienia
                UI.getCurrent().navigate("zamowienie");
            }
        });
        checkoutButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        buttonsLayout.add(continueShoppingButton, checkoutButton);
        add(buttonsLayout);

        updateCartDisplay();
    }

    private void updateCartDisplay() {
        cartItemsLayout.removeAll();
        
        if (cartService.isEmpty()) {
            Paragraph emptyMsg = new Paragraph("Twoj koszyk jest pusty.");
            emptyMsg.getStyle().set("color", "gray");
            emptyMsg.getStyle().set("font-size", "1.2em");
            cartItemsLayout.add(emptyMsg);
            totalPriceSpan.setText("");
        } else {
            for (Map.Entry<Product, Integer> entry : cartService.getCartItems().entrySet()) {
                Product product = entry.getKey();
                Integer quantity = entry.getValue();
                cartItemsLayout.add(createCartItemRow(product, quantity));
            }
            totalPriceSpan.setText("RAZEM: " + cartService.getTotalPrice().setScale(2, RoundingMode.HALF_UP) + " zl");
        }
    }

    private HorizontalLayout createCartItemRow(Product product, int quantity) {
        HorizontalLayout row = new HorizontalLayout();
        row.setWidthFull();
        row.setAlignItems(Alignment.CENTER);
        row.setJustifyContentMode(JustifyContentMode.BETWEEN);
        row.getStyle().set("border-bottom", "1px solid #eee");
        row.getStyle().set("padding", "15px 0");

        // Nazwa produktu
        Span productName = new Span(product.getName());
        productName.getStyle().set("font-weight", "bold");
        productName.getStyle().set("min-width", "200px");

        // Cena jednostkowa
        Span productPrice = new Span(product.getPrice().setScale(2, RoundingMode.HALF_UP) + " zl");
        productPrice.getStyle().set("color", "#666");
        productPrice.getStyle().set("min-width", "100px");

        // Kontrolki ilosci
        HorizontalLayout quantityControls = new HorizontalLayout();
        quantityControls.setAlignItems(Alignment.CENTER);
        quantityControls.setSpacing(false);
        
        Button minusButton = new Button(new Icon(VaadinIcon.MINUS), e -> {
            cartService.decreaseQuantity(product);
            updateCartDisplay();
        });
        minusButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
        
        Span quantitySpan = new Span(String.valueOf(quantity));
        quantitySpan.getStyle().set("padding", "0 15px");
        quantitySpan.getStyle().set("font-weight", "bold");
        
        Button plusButton = new Button(new Icon(VaadinIcon.PLUS), e -> {
            cartService.increaseQuantity(product);
            updateCartDisplay();
        });
        plusButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
        
        quantityControls.add(minusButton, quantitySpan, plusButton);

        // Suma za pozycje
        BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(quantity));
        Span itemTotalPrice = new Span(itemTotal.setScale(2, RoundingMode.HALF_UP) + " zl");
        itemTotalPrice.getStyle().set("font-weight", "bold");
        itemTotalPrice.getStyle().set("color", "#2e7d32");
        itemTotalPrice.getStyle().set("min-width", "100px");

        // Przycisk usun
        Button removeButton = new Button(new Icon(VaadinIcon.TRASH), e -> {
            cartService.removeFromCart(product);
            updateCartDisplay();
            Notification.show("Usunieto: " + product.getName(), 2000, Notification.Position.BOTTOM_CENTER);
        });
        removeButton.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);

        row.add(productName, productPrice, quantityControls, itemTotalPrice, removeButton);
        return row;
    }
}
