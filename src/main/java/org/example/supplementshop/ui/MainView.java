package org.example.supplementshop.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.spring.security.AuthenticationContext;
import org.example.supplementshop.model.Product;
import org.example.supplementshop.model.User;
import org.example.supplementshop.service.ProductService;
import org.example.supplementshop.service.UserService;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;
import java.util.Optional;

/**
 * Glowny widok aplikacji - strona z lista produktow.
 */
@Route("")
@PageTitle("Supplement Shop - Strona Glowna")
@AnonymousAllowed
public class MainView extends VerticalLayout {

    private final ProductService productService;
    private final UserService userService;
    private final AuthenticationContext authContext;

    public MainView(ProductService productService, UserService userService, 
                   AuthenticationContext authContext) {
        this.productService = productService;
        this.userService = userService;
        this.authContext = authContext;
        
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        
        add(createHeader());
        
        H1 title = new H1("Supplement Shop");
        title.getStyle().set("text-align", "center");
        title.getStyle().set("width", "100%");
        
        Paragraph subtitle = new Paragraph("Twoj sklep z suplementami diety");
        subtitle.getStyle().set("text-align", "center");
        subtitle.getStyle().set("width", "100%");
        subtitle.getStyle().set("color", "gray");
        
        add(title, subtitle);
        
        FlexLayout productsGrid = new FlexLayout();
        productsGrid.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        productsGrid.setJustifyContentMode(JustifyContentMode.CENTER);
        productsGrid.getStyle().set("gap", "20px");
        productsGrid.setWidthFull();
        
        List<Product> products = productService.getAllProducts();
        
        for (Product product : products) {
            Div card = createProductCard(product);
            productsGrid.add(card);
        }
        
        add(productsGrid);
    }

    private HorizontalLayout createHeader() {
        HorizontalLayout header = new HorizontalLayout();
        header.setWidthFull();
        header.setJustifyContentMode(JustifyContentMode.END);
        header.setAlignItems(Alignment.CENTER);
        header.getStyle().set("padding", "10px 20px");
        header.getStyle().set("background", "#f5f5f5");
        header.getStyle().set("border-radius", "8px");

        Optional<UserDetails> maybeUser = authContext.getAuthenticatedUser(UserDetails.class);
        
        if (maybeUser.isPresent()) {
            UserDetails userDetails = maybeUser.get();
            Optional<User> user = userService.findByEmail(userDetails.getUsername());
            
            String displayName = user.map(u -> u.getFirstName() + " " + u.getLastName())
                    .orElse(userDetails.getUsername());
            
            Span welcomeText = new Span("Witaj, " + displayName + "!");
            welcomeText.getStyle().set("margin-right", "15px");
            
            boolean isAdmin = userDetails.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            
            if (isAdmin) {
                Button adminButton = new Button("Panel Admina", e -> 
                    getUI().ifPresent(ui -> ui.navigate("admin")));
                adminButton.addThemeVariants(ButtonVariant.LUMO_CONTRAST);
                header.add(welcomeText, adminButton);
            } else {
                header.add(welcomeText);
            }
            
            Button logoutButton = new Button("Wyloguj", e -> authContext.logout());
            logoutButton.addThemeVariants(ButtonVariant.LUMO_ERROR);
            header.add(logoutButton);
            
        } else {
            Button loginButton = new Button("Zaloguj", e -> 
                getUI().ifPresent(ui -> ui.navigate("login")));
            loginButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            
            Button registerButton = new Button("Zarejestruj", e -> 
                getUI().ifPresent(ui -> ui.navigate("register")));
            
            header.add(loginButton, registerButton);
        }
        
        return header;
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
        
        Span price = new Span(product.getPrice() + " zl");
        price.getStyle().set("font-size", "24px");
        price.getStyle().set("font-weight", "bold");
        price.getStyle().set("color", "#2e7d32");
        
        Span stock = new Span("Dostepnych: " + product.getStockQuantity() + " szt.");
        stock.getStyle().set("color", "#999");
        stock.getStyle().set("font-size", "12px");
        stock.getStyle().set("display", "block");
        stock.getStyle().set("margin-top", "5px");
        
        card.add(category, name, description, price, stock);
        return card;
    }
}
