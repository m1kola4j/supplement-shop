package org.example.supplementshop.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

@Route("admin")
@PageTitle("Panel Admina - Supplement Shop")
@RolesAllowed("ADMIN")
public class AdminView extends VerticalLayout {

    public AdminView() {
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        // Header
        HorizontalLayout header = new HorizontalLayout();
        header.setWidthFull();
        header.setJustifyContentMode(JustifyContentMode.BETWEEN);
        header.setAlignItems(Alignment.CENTER);

        H1 title = new H1("Panel Administratora");
        
        Button backButton = new Button("Wroc do sklepu", new Icon(VaadinIcon.ARROW_LEFT));
        backButton.addClickListener(e -> getUI().ifPresent(ui -> ui.navigate("")));
        
        header.add(title, backButton);
        add(header);

        // Menu kafelkowe
        HorizontalLayout menuLayout = new HorizontalLayout();
        menuLayout.setWidthFull();
        menuLayout.setJustifyContentMode(JustifyContentMode.CENTER);
        menuLayout.getStyle().set("gap", "30px");
        menuLayout.getStyle().set("flex-wrap", "wrap");

        // Kafelek - Zamowienia
        VerticalLayout ordersCard = createMenuCard(
            VaadinIcon.CART,
            "Zamowienia",
            "Zarzadzaj zamowieniami klientow",
            "admin/zamowienia"
        );

        // Kafelek - Produkty (placeholder)
        VerticalLayout productsCard = createMenuCard(
            VaadinIcon.PACKAGE,
            "Produkty",
            "Zarzadzaj produktami w sklepie",
            "admin/produkty"
        );

        // Kafelek - Uzytkownicy (placeholder)
        VerticalLayout usersCard = createMenuCard(
            VaadinIcon.USERS,
            "Uzytkownicy",
            "Zarzadzaj uzytkownikami",
            "admin/uzytkownicy"
        );

        // Kafelek - Kategorie (placeholder)
        VerticalLayout categoriesCard = createMenuCard(
            VaadinIcon.FOLDER,
            "Kategorie",
            "Zarzadzaj kategoriami produktow",
            "admin/kategorie"
        );

        menuLayout.add(ordersCard, productsCard, usersCard, categoriesCard);
        add(menuLayout);
    }

    private VerticalLayout createMenuCard(VaadinIcon icon, String title, String description, String route) {
        VerticalLayout card = new VerticalLayout();
        card.setAlignItems(Alignment.CENTER);
        card.setJustifyContentMode(JustifyContentMode.CENTER);
        card.setWidth("220px");
        card.setHeight("200px");
        card.getStyle().set("background", "#f5f5f5");
        card.getStyle().set("border-radius", "12px");
        card.getStyle().set("cursor", "pointer");
        card.getStyle().set("transition", "transform 0.2s, box-shadow 0.2s");

        Icon cardIcon = new Icon(icon);
        cardIcon.setSize("50px");
        cardIcon.setColor("#1976d2");

        Paragraph cardTitle = new Paragraph(title);
        cardTitle.getStyle().set("font-weight", "bold");
        cardTitle.getStyle().set("font-size", "1.2em");
        cardTitle.getStyle().set("margin", "10px 0 5px 0");

        Paragraph cardDesc = new Paragraph(description);
        cardDesc.getStyle().set("color", "#666");
        cardDesc.getStyle().set("font-size", "0.9em");
        cardDesc.getStyle().set("text-align", "center");

        card.add(cardIcon, cardTitle, cardDesc);

        card.addClickListener(e -> getUI().ifPresent(ui -> ui.navigate(route)));

        return card;
    }
}

