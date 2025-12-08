package org.example.supplementshop.ui;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.example.supplementshop.model.Product;
import org.example.supplementshop.service.ProductService;

import java.util.List;

/**
 * Główny widok aplikacji - strona z listą produktów.
 */
@Route("")
@PageTitle("Supplement Shop - Strona Główna")
public class MainView extends VerticalLayout {

    private final ProductService productService;

    public MainView(ProductService productService) {
        this.productService = productService;
        
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        
        // Nagłówek
        H1 title = new H1("Supplement Shop");
        title.getStyle().set("text-align", "center");
        title.getStyle().set("width", "100%");
        
        Paragraph subtitle = new Paragraph("Twój sklep z suplementami diety");
        subtitle.getStyle().set("text-align", "center");
        subtitle.getStyle().set("width", "100%");
        subtitle.getStyle().set("color", "gray");
        
        add(title, subtitle);
        
        // Lista produktów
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

    private Div createProductCard(Product product) {
        Div card = new Div();
        card.getStyle().set("border", "1px solid #ddd");
        card.getStyle().set("border-radius", "8px");
        card.getStyle().set("padding", "20px");
        card.getStyle().set("width", "280px");
        card.getStyle().set("box-shadow", "0 2px 4px rgba(0,0,0,0.1)");
        card.getStyle().set("background", "white");
        
        // Kategoria
        Span category = new Span(product.getCategory());
        category.getStyle().set("background", "#e3f2fd");
        category.getStyle().set("color", "#1976d2");
        category.getStyle().set("padding", "4px 8px");
        category.getStyle().set("border-radius", "4px");
        category.getStyle().set("font-size", "12px");
        
        // Nazwa produktu
        H3 name = new H3(product.getName());
        name.getStyle().set("margin", "10px 0");
        
        // Opis
        Paragraph description = new Paragraph(product.getDescription());
        description.getStyle().set("color", "#666");
        description.getStyle().set("font-size", "14px");
        description.getStyle().set("min-height", "60px");
        
        // Cena
        Span price = new Span(product.getPrice() + " zł");
        price.getStyle().set("font-size", "24px");
        price.getStyle().set("font-weight", "bold");
        price.getStyle().set("color", "#2e7d32");
        
        // Stan magazynowy
        Span stock = new Span("Dostępnych: " + product.getStockQuantity() + " szt.");
        stock.getStyle().set("color", "#999");
        stock.getStyle().set("font-size", "12px");
        stock.getStyle().set("display", "block");
        stock.getStyle().set("margin-top", "5px");
        
        card.add(category, name, description, price, stock);
        return card;
    }
}
