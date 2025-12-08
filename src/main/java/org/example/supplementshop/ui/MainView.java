package org.example.supplementshop.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import org.example.supplementshop.model.Product;
import org.example.supplementshop.model.User;
import org.example.supplementshop.service.CartService;
import org.example.supplementshop.service.ProductService;
import org.example.supplementshop.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Route("")
@PageTitle("Supplement Shop - Strona Główna")
@AnonymousAllowed
public class MainView extends VerticalLayout {

    private final ProductService productService;
    private final UserService userService;
    private final CartService cartService;
    private Span cartCountSpan;

    private FlexLayout productsGrid;
    private ComboBox<String> categoryFilter;
    private ComboBox<String> sortSelect;

    public MainView(ProductService productService, UserService userService, CartService cartService) {
        this.productService = productService;
        this.userService = userService;
        this.cartService = cartService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(createHeader());

        H1 title = new H1("Supplement Shop");
        title.getStyle().set("text-align", "center");
        title.getStyle().set("width", "100%");

        Paragraph subtitle = new Paragraph("Twój sklep z suplementami diety");
        subtitle.getStyle().set("text-align", "center");
        subtitle.getStyle().set("width", "100%");
        subtitle.getStyle().set("color", "gray");

        add(title, subtitle);

        // Filtry i sortowanie
        add(createFiltersLayout());

        // Siatka produktów
        productsGrid = new FlexLayout();
        productsGrid.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        productsGrid.setJustifyContentMode(JustifyContentMode.CENTER);
        productsGrid.getStyle().set("gap", "20px");
        productsGrid.setWidthFull();

        add(productsGrid);

        refreshProducts();
    }

    private HorizontalLayout createFiltersLayout() {
        HorizontalLayout filtersLayout = new HorizontalLayout();
        filtersLayout.setWidthFull();
        filtersLayout.setJustifyContentMode(JustifyContentMode.CENTER);
        filtersLayout.setAlignItems(Alignment.END);
        filtersLayout.getStyle().set("gap", "20px");
        filtersLayout.getStyle().set("padding", "10px 0");
        filtersLayout.getStyle().set("background", "#fafafa");
        filtersLayout.getStyle().set("border-radius", "8px");
        filtersLayout.getStyle().set("margin-bottom", "10px");

        // Filtr kategorii
        categoryFilter = new ComboBox<>("Kategoria");
        categoryFilter.setItems(getCategories());
        categoryFilter.setPlaceholder("Wszystkie");
        categoryFilter.setClearButtonVisible(true);
        categoryFilter.setWidth("200px");
        categoryFilter.addValueChangeListener(e -> refreshProducts());

        // Sortowanie
        sortSelect = new ComboBox<>("Sortuj");
        sortSelect.setItems(
            "Domyślnie",
            "Cena: rosnąco",
            "Cena: malejąco",
            "Nazwa: A-Z",
            "Nazwa: Z-A"
        );
        sortSelect.setValue("Domyślnie");
        sortSelect.setWidth("180px");
        sortSelect.addValueChangeListener(e -> refreshProducts());

        filtersLayout.add(categoryFilter, sortSelect);
        return filtersLayout;
    }

    private List<String> getCategories() {
        return productService.getAllProducts().stream()
                .map(Product::getCategory)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    private void refreshProducts() {
        productsGrid.removeAll();

        List<Product> products = productService.getAllProducts();

        // Filtrowanie po kategorii
        String selectedCategory = categoryFilter.getValue();
        if (selectedCategory != null && !selectedCategory.isEmpty()) {
            products = products.stream()
                    .filter(p -> p.getCategory().equals(selectedCategory))
                    .collect(Collectors.toList());
        }

        // Sortowanie
        String sortOption = sortSelect.getValue();
        if (sortOption != null) {
            switch (sortOption) {
                case "Cena: rosnąco" -> products.sort(Comparator.comparing(Product::getPrice));
                case "Cena: malejąco" -> products.sort(Comparator.comparing(Product::getPrice).reversed());
                case "Nazwa: A-Z" -> products.sort(Comparator.comparing(Product::getName));
                case "Nazwa: Z-A" -> products.sort(Comparator.comparing(Product::getName).reversed());
            }
        }

        // Wyświetlenie produktów
        for (Product product : products) {
            Div card = createProductCard(product);
            productsGrid.add(card);
        }

        // Komunikat gdy brak produktów
        if (products.isEmpty()) {
            Paragraph noProducts = new Paragraph("Brak produktów spełniających kryteria.");
            noProducts.getStyle().set("color", "gray");
            noProducts.getStyle().set("font-size", "1.2em");
            noProducts.getStyle().set("width", "100%");
            noProducts.getStyle().set("text-align", "center");
            productsGrid.add(noProducts);
        }
    }

    private boolean isLoggedIn() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated() &&
               !"anonymousUser".equals(auth.getPrincipal());
    }

    private HorizontalLayout createHeader() {
        HorizontalLayout header = new HorizontalLayout();
        header.setWidthFull();
        header.setJustifyContentMode(JustifyContentMode.END);
        header.setAlignItems(Alignment.CENTER);
        header.getStyle().set("padding", "10px 20px");
        header.getStyle().set("background", "#f5f5f5");
        header.getStyle().set("border-radius", "8px");

        if (isLoggedIn()) {
            Button cartButton = new Button(new Icon(VaadinIcon.CART));
            cartButton.addClickListener(e -> getUI().ifPresent(ui -> ui.navigate("koszyk")));

            cartCountSpan = new Span(String.valueOf(cartService.getTotalItemsCount()));
            cartCountSpan.getStyle().set("background", "#1976d2");
            cartCountSpan.getStyle().set("color", "white");
            cartCountSpan.getStyle().set("border-radius", "50%");
            cartCountSpan.getStyle().set("padding", "2px 8px");
            cartCountSpan.getStyle().set("font-size", "12px");
            cartCountSpan.getStyle().set("margin-left", "5px");

            HorizontalLayout cartLayout = new HorizontalLayout(cartButton, cartCountSpan);
            cartLayout.setAlignItems(Alignment.CENTER);
            cartLayout.setSpacing(false);
            cartLayout.getStyle().set("margin-right", "20px");

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName();
            Optional<User> user = userService.findByEmail(email);

            String displayName = user.map(u -> u.getFirstName() + " " + u.getLastName())
                    .orElse(email);

            Span welcomeText = new Span("Witaj, " + displayName + "!");
            welcomeText.getStyle().set("margin-right", "15px");

            header.add(cartLayout, welcomeText);

            Button ordersButton = new Button("Moje zamówienia");
            ordersButton.addClickListener(e -> getUI().ifPresent(ui -> ui.navigate("moje-zamowienia")));
            header.add(ordersButton);

            boolean isAdmin = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

            if (isAdmin) {
                Button adminButton = new Button("Panel Admina");
                adminButton.addClickListener(e -> getUI().ifPresent(ui -> ui.navigate("admin")));
                adminButton.addThemeVariants(ButtonVariant.LUMO_CONTRAST);
                header.add(adminButton);
            }

            Button logoutButton = new Button("Wyloguj");
            logoutButton.addThemeVariants(ButtonVariant.LUMO_ERROR);
            logoutButton.addClickListener(e -> getUI().ifPresent(ui -> ui.getPage().setLocation("/do-logout")));
            header.add(logoutButton);

        } else {
            Button loginButton = new Button("Zaloguj");
            loginButton.addClickListener(e -> getUI().ifPresent(ui -> ui.navigate("login")));
            loginButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

            Button registerButton = new Button("Zarejestruj");
            registerButton.addClickListener(e -> getUI().ifPresent(ui -> ui.navigate("register")));

            header.add(loginButton, registerButton);
        }

        return header;
    }

    private void updateCartCount() {
        if (cartCountSpan != null) {
            cartCountSpan.setText(String.valueOf(cartService.getTotalItemsCount()));
        }
    }

    private Div createProductCard(Product product) {
        Div card = new Div();
        card.getStyle().set("border", "1px solid #ddd");
        card.getStyle().set("border-radius", "8px");
        card.getStyle().set("padding", "20px");
        card.getStyle().set("width", "280px");
        card.getStyle().set("box-shadow", "0 2px 4px rgba(0,0,0,0.1)");
        card.getStyle().set("background", "white");

        Span category = new Span(product.getCategory());
        category.getStyle().set("background", "#e3f2fd");
        category.getStyle().set("color", "#1976d2");
        category.getStyle().set("padding", "4px 8px");
        category.getStyle().set("border-radius", "4px");
        category.getStyle().set("font-size", "12px");

        H3 name = new H3(product.getName());
        name.getStyle().set("margin", "10px 0");

        Paragraph description = new Paragraph(product.getDescription());
        description.getStyle().set("color", "#666");
        description.getStyle().set("font-size", "14px");
        description.getStyle().set("min-height", "60px");

        Span price = new Span(product.getPrice() + " zł");
        price.getStyle().set("font-size", "24px");
        price.getStyle().set("font-weight", "bold");
        price.getStyle().set("color", "#2e7d32");

        Span stock = new Span("Dostępnych: " + product.getStockQuantity() + " szt.");
        stock.getStyle().set("color", "#999");
        stock.getStyle().set("font-size", "12px");
        stock.getStyle().set("display", "block");
        stock.getStyle().set("margin-top", "5px");

        card.add(category, name, description, price, stock);

        if (isLoggedIn()) {
            Button addToCartButton = new Button("Dodaj do koszyka", new Icon(VaadinIcon.CART));
            addToCartButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            addToCartButton.setWidthFull();
            addToCartButton.getStyle().set("margin-top", "15px");
            addToCartButton.addClickListener(e -> {
                cartService.addToCart(product);
                updateCartCount();
                Notification.show("Dodano do koszyka: " + product.getName(), 2000, Notification.Position.BOTTOM_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            });
            card.add(addToCartButton);
        }

        return card;
    }
}
