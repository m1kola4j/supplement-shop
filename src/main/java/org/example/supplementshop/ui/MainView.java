package org.example.supplementshop.ui;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/**
 * Main view of the Supplement Shop application.
 * This is the landing page that users see when they first visit the site.
 */
@Route("")
@PageTitle("Supplement Shop - Strona Glowna")
public class MainView extends VerticalLayout {

    public MainView() {
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        H1 title = new H1("Supplement Shop");
        
        Paragraph subtitle = new Paragraph("Twoj sklep z suplementami diety");
        subtitle.getStyle().set("font-size", "1.2em");
        subtitle.getStyle().set("color", "gray");

        Paragraph status = new Paragraph("Aplikacja dziala poprawnie!");
        status.getStyle().set("color", "green");
        status.getStyle().set("font-weight", "bold");

        add(title, subtitle, status);
    }
}
