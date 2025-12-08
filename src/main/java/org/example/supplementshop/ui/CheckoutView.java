package org.example.supplementshop.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import org.example.supplementshop.model.Order;
import org.example.supplementshop.model.Product;
import org.example.supplementshop.model.User;
import org.example.supplementshop.service.CartService;
import org.example.supplementshop.service.OrderService;
import org.example.supplementshop.service.UserService;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.Optional;

@Route("zamowienie")
@PageTitle("Zamówienie - Supplement Shop")
@PermitAll
public class CheckoutView extends VerticalLayout {

    private final CartService cartService;
    private final OrderService orderService;
    private final UserService userService;

    private TextField firstNameField;
    private TextField lastNameField;
    private TextField streetField;
    private TextField cityField;
    private TextField postalCodeField;
    private TextField phoneField;
    private TextArea notesField;
    private RadioButtonGroup<String> paymentMethod;

    public CheckoutView(CartService cartService, OrderService orderService, UserService userService) {
        this.cartService = cartService;
        this.orderService = orderService;
        this.userService = userService;

        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setPadding(true);

        if (cartService.isEmpty()) {
            add(new H1("Koszyk jest pusty"));
            Button backButton = new Button("Wróć do sklepu", e -> UI.getCurrent().navigate(""));
            backButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            add(backButton);
            return;
        }

        add(new H1("Składanie zamówienia"));

        HorizontalLayout mainLayout = new HorizontalLayout();
        mainLayout.setWidth("100%");
        mainLayout.setMaxWidth("1200px");

        VerticalLayout formLayout = createFormLayout();
        formLayout.setWidth("60%");

        VerticalLayout summaryLayout = createSummaryLayout();
        summaryLayout.setWidth("40%");

        mainLayout.add(formLayout, summaryLayout);
        add(mainLayout);
    }

    private VerticalLayout createFormLayout() {
        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(true);
        layout.getStyle().set("background", "#f9f9f9");
        layout.getStyle().set("border-radius", "8px");

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<User> userOpt = userService.findByEmail(email);
        User user = userOpt.orElse(null);

        H3 deliveryTitle = new H3("Dane dostawy");
        layout.add(deliveryTitle);

        // Imię
        firstNameField = new TextField("Imię");
        firstNameField.setWidthFull();
        firstNameField.setRequired(true);
        firstNameField.setMinLength(2);
        firstNameField.setMaxLength(50);
        firstNameField.setErrorMessage("Imię musi mieć 2-50 znaków");
        firstNameField.getElement().setAttribute("autocomplete", "off");
        if (user != null) firstNameField.setValue(user.getFirstName());

        // Nazwisko
        lastNameField = new TextField("Nazwisko");
        lastNameField.setWidthFull();
        lastNameField.setRequired(true);
        lastNameField.setMinLength(2);
        lastNameField.setMaxLength(50);
        lastNameField.setErrorMessage("Nazwisko musi mieć 2-50 znaków");
        lastNameField.getElement().setAttribute("autocomplete", "off");
        if (user != null) lastNameField.setValue(user.getLastName());

        HorizontalLayout nameLayout = new HorizontalLayout(firstNameField, lastNameField);
        nameLayout.setWidthFull();
        layout.add(nameLayout);

        // Ulica
        streetField = new TextField("Ulica i numer");
        streetField.setWidthFull();
        streetField.setRequired(true);
        streetField.setMinLength(5);
        streetField.setMaxLength(100);
        streetField.setErrorMessage("Podaj poprawny adres (min. 5 znaków)");
        streetField.getElement().setAttribute("autocomplete", "off");
        layout.add(streetField);

        // Miasto
        cityField = new TextField("Miasto");
        cityField.setRequired(true);
        cityField.setMinLength(2);
        cityField.setMaxLength(50);
        cityField.setErrorMessage("Podaj nazwę miasta");
        cityField.getElement().setAttribute("autocomplete", "off");

        // Kod pocztowy
        postalCodeField = new TextField("Kod pocztowy");
        postalCodeField.setRequired(true);
        postalCodeField.setPattern("[0-9]{2}-[0-9]{3}");
        postalCodeField.setErrorMessage("Format: 00-000");
        postalCodeField.setMaxLength(6);
        postalCodeField.getElement().setAttribute("autocomplete", "off");

        HorizontalLayout cityLayout = new HorizontalLayout(postalCodeField, cityField);
        cityLayout.setWidthFull();
        cityField.setWidth("70%");
        postalCodeField.setWidth("30%");
        layout.add(cityLayout);

        // Telefon
        phoneField = new TextField("Telefon");
        phoneField.setWidthFull();
        phoneField.setRequired(true);
        phoneField.setPattern("[0-9]{9,12}");
        phoneField.setMinLength(9);
        phoneField.setMaxLength(12);
        phoneField.setErrorMessage("Podaj numer telefonu (9-12 cyfr)");
        phoneField.getElement().setAttribute("autocomplete", "off");
        layout.add(phoneField);

        // Uwagi
        notesField = new TextArea("Uwagi do zamówienia (opcjonalne)");
        notesField.setWidthFull();
        notesField.setMaxLength(500);
        notesField.getElement().setAttribute("autocomplete", "off");
        layout.add(notesField);

        H3 paymentTitle = new H3("Metoda płatności");
        layout.add(paymentTitle);

        paymentMethod = new RadioButtonGroup<>();
        paymentMethod.setItems("PRZELEW", "PRZY_ODBIORZE", "BLIK");
        paymentMethod.setItemLabelGenerator(item -> switch (item) {
            case "PRZELEW" -> "Przelew bankowy";
            case "PRZY_ODBIORZE" -> "Płatność przy odbiorze (+5 zł)";
            case "BLIK" -> "BLIK";
            default -> item;
        });
        paymentMethod.setValue("PRZELEW");
        layout.add(paymentMethod);

        return layout;
    }

    private VerticalLayout createSummaryLayout() {
        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(true);
        layout.getStyle().set("background", "#fff");
        layout.getStyle().set("border", "1px solid #ddd");
        layout.getStyle().set("border-radius", "8px");

        H3 summaryTitle = new H3("Podsumowanie zamówienia");
        layout.add(summaryTitle);

        Map<Product, Integer> items = cartService.getCartItems();
        for (Map.Entry<Product, Integer> entry : items.entrySet()) {
            Product product = entry.getKey();
            Integer quantity = entry.getValue();
            BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(quantity));

            HorizontalLayout itemRow = new HorizontalLayout();
            itemRow.setWidthFull();
            itemRow.setJustifyContentMode(JustifyContentMode.BETWEEN);

            Span itemName = new Span(product.getName() + " x" + quantity);
            Span itemPrice = new Span(itemTotal.setScale(2, RoundingMode.HALF_UP) + " zł");
            itemPrice.getStyle().set("font-weight", "bold");

            itemRow.add(itemName, itemPrice);
            layout.add(itemRow);
        }

        layout.add(new Span("---"));

        HorizontalLayout totalRow = new HorizontalLayout();
        totalRow.setWidthFull();
        totalRow.setJustifyContentMode(JustifyContentMode.BETWEEN);
        
        Span totalLabel = new Span("RAZEM:");
        totalLabel.getStyle().set("font-weight", "bold");
        totalLabel.getStyle().set("font-size", "1.2em");
        
        Span totalPrice = new Span(cartService.getTotalPrice().setScale(2, RoundingMode.HALF_UP) + " zł");
        totalPrice.getStyle().set("font-weight", "bold");
        totalPrice.getStyle().set("font-size", "1.2em");
        totalPrice.getStyle().set("color", "#2e7d32");

        totalRow.add(totalLabel, totalPrice);
        layout.add(totalRow);

        Button submitButton = new Button("Złóż zamówienie", e -> submitOrder());
        submitButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_LARGE);
        submitButton.setWidthFull();
        submitButton.getStyle().set("margin-top", "20px");
        layout.add(submitButton);

        Button cancelButton = new Button("Wróć do koszyka", e -> UI.getCurrent().navigate("koszyk"));
        cancelButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        cancelButton.setWidthFull();
        layout.add(cancelButton);

        return layout;
    }

    private void submitOrder() {
        // Walidacja pól
        boolean hasErrors = false;
        
        if (firstNameField.isEmpty() || firstNameField.getValue().length() < 2) {
            firstNameField.setInvalid(true);
            hasErrors = true;
        } else {
            firstNameField.setInvalid(false);
        }
        
        if (lastNameField.isEmpty() || lastNameField.getValue().length() < 2) {
            lastNameField.setInvalid(true);
            hasErrors = true;
        } else {
            lastNameField.setInvalid(false);
        }
        
        if (streetField.isEmpty() || streetField.getValue().length() < 5) {
            streetField.setInvalid(true);
            hasErrors = true;
        } else {
            streetField.setInvalid(false);
        }
        
        if (cityField.isEmpty() || cityField.getValue().length() < 2) {
            cityField.setInvalid(true);
            hasErrors = true;
        } else {
            cityField.setInvalid(false);
        }
        
        String postalCode = postalCodeField.getValue();
        if (postalCode.isEmpty() || !postalCode.matches("[0-9]{2}-[0-9]{3}")) {
            postalCodeField.setInvalid(true);
            hasErrors = true;
        } else {
            postalCodeField.setInvalid(false);
        }
        
        String phone = phoneField.getValue().replaceAll("[^0-9]", "");
        if (phone.length() < 9 || phone.length() > 12) {
            phoneField.setInvalid(true);
            hasErrors = true;
        } else {
            phoneField.setInvalid(false);
        }
        
        if (hasErrors) {
            Notification.show("Popraw błędy w formularzu!", 3000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }

        try {
            String email = SecurityContextHolder.getContext().getAuthentication().getName();
            Optional<User> userOpt = userService.findByEmail(email);
            
            if (userOpt.isEmpty()) {
                Notification.show("Błąd: użytkownik nie znaleziony", 3000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }

            User user = userOpt.get();
            Map<Product, Integer> items = cartService.getCartItems();

            Order order = orderService.createOrder(
                user,
                items,
                firstNameField.getValue().trim(),
                lastNameField.getValue().trim(),
                streetField.getValue().trim(),
                cityField.getValue().trim(),
                postalCodeField.getValue().trim(),
                phone,
                notesField.getValue() != null ? notesField.getValue().trim() : "",
                paymentMethod.getValue()
            );

            cartService.clearCart();
            UI.getCurrent().navigate("zamowienie-potwierdzone/" + order.getId());

        } catch (Exception e) {
            Notification.show("Błąd podczas składania zamówienia: " + e.getMessage(), 
                    3000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
}
