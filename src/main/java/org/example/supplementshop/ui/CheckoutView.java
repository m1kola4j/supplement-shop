package org.example.supplementshop.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

/**
 * Widok skladania zamowienia.
 * (Placeholder - pelna funkcjonalnosc w przyszlosci)
 */
@Route("zamowienie")
@PageTitle("Zamowienie - Supplement Shop")
@PermitAll
public class CheckoutView extends VerticalLayout {

    public CheckoutView() {
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        H1 title = new H1("Skladanie zamowienia");
        
        Paragraph info = new Paragraph("Ta strona bedzie zawierac formularz zamowienia.");
        info.getStyle().set("color", "gray");
        
        Paragraph comingSoon = new Paragraph("Funkcjonalnosc w trakcie implementacji...");
        comingSoon.getStyle().set("font-style", "italic");
        
        Button backButton = new Button("Wroc do koszyka", e -> 
            getUI().ifPresent(ui -> ui.navigate("koszyk")));
        backButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        backButton.getStyle().set("margin-top", "20px");

        add(title, info, comingSoon, backButton);
    }
}
