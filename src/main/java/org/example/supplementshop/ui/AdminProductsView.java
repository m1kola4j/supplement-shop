package org.example.supplementshop.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamResource;
import jakarta.annotation.security.RolesAllowed;
import org.example.supplementshop.model.Product;
import org.example.supplementshop.service.ExportService;
import org.example.supplementshop.service.ProductService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Route("admin/produkty")
@PageTitle("Produkty - Panel Admina")
@RolesAllowed("ADMIN")
public class AdminProductsView extends VerticalLayout {

    private final ProductService productService;
    private final ExportService exportService;
    private Grid<Product> grid;
    private ComboBox<String> categoryFilter;

    public AdminProductsView(ProductService productService, ExportService exportService) {
        this.productService = productService;
        this.exportService = exportService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        HorizontalLayout header = new HorizontalLayout();
        header.setWidthFull();
        header.setJustifyContentMode(JustifyContentMode.BETWEEN);
        header.setAlignItems(Alignment.CENTER);

        H1 title = new H1("Zarządzanie produktami");

        HorizontalLayout buttons = new HorizontalLayout();
        buttons.setAlignItems(Alignment.CENTER);
        
        // Przyciski eksportu
        Anchor jsonExport = createJsonExportLink();
        Anchor csvExport = createCsvExportLink();
        
        Button addButton = new Button("Dodaj produkt", new Icon(VaadinIcon.PLUS));
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(e -> showProductDialog(null));

        Button backButton = new Button("Wróć", new Icon(VaadinIcon.ARROW_LEFT));
        backButton.addClickListener(e -> getUI().ifPresent(ui -> ui.navigate("admin")));

        buttons.add(jsonExport, csvExport, addButton, backButton);
        header.add(title, buttons);
        add(header);

        HorizontalLayout filterLayout = new HorizontalLayout();
        filterLayout.setAlignItems(Alignment.END);
        
        categoryFilter = new ComboBox<>("Filtruj po kategorii");
        categoryFilter.setPlaceholder("Wszystkie");
        categoryFilter.setClearButtonVisible(true);
        categoryFilter.setWidth("200px");
        categoryFilter.addValueChangeListener(e -> refreshGrid());
        
        filterLayout.add(categoryFilter);
        add(filterLayout);

        createGrid();
        add(grid);

        refreshCategories();
        refreshGrid();
    }

    private Anchor createJsonExportLink() {
        String filename = "produkty_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm")) + ".json";
        StreamResource resource = new StreamResource(filename, exportService::exportProductsToJson);
        resource.setContentType("application/json");
        resource.setCacheTime(0);
        
        Anchor anchor = new Anchor(resource, "");
        Button jsonButton = new Button("Eksportuj JSON", new Icon(VaadinIcon.DOWNLOAD));
        jsonButton.addThemeVariants(ButtonVariant.LUMO_SUCCESS);
        anchor.add(jsonButton);
        anchor.getElement().setAttribute("download", true);
        
        return anchor;
    }

    private Anchor createCsvExportLink() {
        String filename = "produkty_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm")) + ".csv";
        StreamResource resource = new StreamResource(filename, exportService::exportProductsToCsv);
        resource.setContentType("text/csv");
        resource.setCacheTime(0);
        
        Anchor anchor = new Anchor(resource, "");
        Button csvButton = new Button("Eksportuj CSV", new Icon(VaadinIcon.DOWNLOAD_ALT));
        csvButton.addThemeVariants(ButtonVariant.LUMO_CONTRAST);
        anchor.add(csvButton);
        anchor.getElement().setAttribute("download", true);
        
        return anchor;
    }

    private void createGrid() {
        grid = new Grid<>(Product.class, false);
        grid.setHeight("500px");

        grid.addColumn(Product::getId)
                .setHeader("ID")
                .setWidth("80px")
                .setFlexGrow(0);

        grid.addColumn(Product::getName)
                .setHeader("Nazwa")
                .setWidth("200px")
                .setFlexGrow(0);

        grid.addComponentColumn(product -> {
            Span category = new Span(product.getCategory());
            category.getStyle().set("background", "#e3f2fd");
            category.getStyle().set("color", "#1976d2");
            category.getStyle().set("padding", "4px 8px");
            category.getStyle().set("border-radius", "4px");
            category.getStyle().set("font-size", "12px");
            return category;
        }).setHeader("Kategoria").setWidth("150px").setFlexGrow(0);

        grid.addColumn(product -> product.getPrice().setScale(2, RoundingMode.HALF_UP) + " zł")
                .setHeader("Cena")
                .setWidth("100px")
                .setFlexGrow(0);

        grid.addColumn(Product::getStockQuantity)
                .setHeader("Stan magazynowy")
                .setWidth("130px")
                .setFlexGrow(0);

        grid.addColumn(product -> {
            String desc = product.getDescription();
            return desc.length() > 50 ? desc.substring(0, 50) + "..." : desc;
        }).setHeader("Opis").setFlexGrow(1);

        grid.addComponentColumn(product -> {
            HorizontalLayout actions = new HorizontalLayout();
            actions.setSpacing(true);

            Button editButton = new Button(new Icon(VaadinIcon.EDIT));
            editButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_PRIMARY);
            editButton.addClickListener(e -> showProductDialog(product));

            Button deleteButton = new Button(new Icon(VaadinIcon.TRASH));
            deleteButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);
            deleteButton.addClickListener(e -> confirmDelete(product));

            actions.add(editButton, deleteButton);
            return actions;
        }).setHeader("Akcje").setWidth("120px").setFlexGrow(0);
    }

    private void refreshCategories() {
        List<String> categories = productService.getAllProducts().stream()
                .map(Product::getCategory)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        categoryFilter.setItems(categories);
    }

    private void refreshGrid() {
        List<Product> products = productService.getAllProducts();
        
        String selectedCategory = categoryFilter.getValue();
        if (selectedCategory != null && !selectedCategory.isEmpty()) {
            products = products.stream()
                    .filter(p -> p.getCategory().equals(selectedCategory))
                    .collect(Collectors.toList());
        }
        
        grid.setItems(products);
    }

    private void showProductDialog(Product product) {
        boolean isNew = product == null;
        Product editProduct = isNew ? new Product() : product;

        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(isNew ? "Dodaj produkt" : "Edytuj produkt #" + product.getId());
        dialog.setWidth("600px");

        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);
        content.setSpacing(true);

        TextField nameField = new TextField("Nazwa");
        nameField.setWidthFull();
        nameField.setRequired(true);
        nameField.setValue(isNew ? "" : editProduct.getName());

        TextArea descField = new TextArea("Opis");
        descField.setWidthFull();
        descField.setHeight("100px");
        descField.setValue(isNew ? "" : editProduct.getDescription());

        HorizontalLayout row1 = new HorizontalLayout();
        row1.setWidthFull();

        NumberField priceField = new NumberField("Cena (zł)");
        priceField.setMin(0);
        priceField.setStep(0.01);
        priceField.setRequired(true);
        priceField.setWidth("50%");
        priceField.setValue(isNew ? 0.0 : editProduct.getPrice().doubleValue());

        NumberField stockField = new NumberField("Stan magazynowy");
        stockField.setMin(0);
        stockField.setStep(1);
        stockField.setRequired(true);
        stockField.setWidth("50%");
        stockField.setValue(isNew ? 0.0 : (double) editProduct.getStockQuantity());

        row1.add(priceField, stockField);

        ComboBox<String> categoryField = new ComboBox<>("Kategoria");
        categoryField.setWidthFull();
        categoryField.setRequired(true);
        categoryField.setAllowCustomValue(true);
        
        List<String> existingCategories = productService.getAllProducts().stream()
                .map(Product::getCategory)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        categoryField.setItems(existingCategories);
        
        if (!isNew && editProduct.getCategory() != null) {
            categoryField.setValue(editProduct.getCategory());
        }
        
        categoryField.addCustomValueSetListener(e -> {
            String customValue = e.getDetail();
            categoryField.setValue(customValue);
        });

        content.add(nameField, descField, row1, categoryField);
        dialog.add(content);

        Button cancelButton = new Button("Anuluj", e -> dialog.close());
        Button saveButton = new Button("Zapisz", e -> {
            if (nameField.isEmpty() || priceField.isEmpty() || stockField.isEmpty() || 
                categoryField.isEmpty() || categoryField.getValue() == null) {
                Notification.show("Wypełnij wszystkie wymagane pola", 3000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }

            editProduct.setName(nameField.getValue());
            editProduct.setDescription(descField.getValue());
            editProduct.setPrice(BigDecimal.valueOf(priceField.getValue()));
            editProduct.setStockQuantity(stockField.getValue().intValue());
            editProduct.setCategory(categoryField.getValue());

            productService.saveProduct(editProduct);
            refreshCategories();
            refreshGrid();
            
            dialog.close();
            Notification.show(isNew ? "Produkt dodany" : "Produkt zaktualizowany", 3000, Notification.Position.BOTTOM_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        dialog.getFooter().add(cancelButton, saveButton);
        dialog.open();
    }

    private void confirmDelete(Product product) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Potwierdź usunięcie");
        dialog.setWidth("400px");

        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);
        content.add(new Span("Czy na pewno chcesz usunąć produkt: " + product.getName() + "?"));
        dialog.add(content);

        Button cancelButton = new Button("Anuluj", e -> dialog.close());
        Button deleteButton = new Button("Usuń", e -> {
            productService.deleteProduct(product.getId());
            refreshCategories();
            refreshGrid();
            dialog.close();
            Notification.show("Produkt usunięty", 3000, Notification.Position.BOTTOM_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        });
        deleteButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);

        dialog.getFooter().add(cancelButton, deleteButton);
        dialog.open();
    }
}
