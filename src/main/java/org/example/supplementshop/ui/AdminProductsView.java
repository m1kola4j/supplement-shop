package org.example.supplementshop.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

@Route("admin/produkty")
@PageTitle("Produkty - Panel Admina")
@RolesAllowed("ADMIN")
public class AdminProductsView extends VerticalLayout {

    public AdminProductsView() {
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        Icon icon = new Icon(VaadinIcon.PACKAGE);
        icon.setSize("80px");
        icon.setColor("#ccc");

        H1 title = new H1("Zarzadzanie produktami");
        Paragraph info = new Paragraph("Funkcjonalnosc w przygotowaniu...");
        info.getStyle().set("color", "gray");

        Button backButton = new Button("Wroc do panelu", e -> 
            getUI().ifPresent(ui -> ui.navigate("admin")));

        add(icon, title, info, backButton);
    }
}

