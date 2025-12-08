package org.example.supplementshop.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinServletRequest;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import jakarta.servlet.http.HttpServletRequest;
import org.example.supplementshop.service.UserService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;

/**
 * Widok rejestracji - po rejestracji automatyczne logowanie i przekierowanie.
 */
@Route("register")
@PageTitle("Rejestracja | Supplement Shop")
@AnonymousAllowed
public class RegisterView extends VerticalLayout {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;

    private final TextField firstName = new TextField("Imie");
    private final TextField lastName = new TextField("Nazwisko");
    private final EmailField email = new EmailField("Email");
    private final PasswordField password = new PasswordField("Haslo");
    private final PasswordField confirmPassword = new PasswordField("Potwierdz haslo");

    public RegisterView(UserService userService, AuthenticationManager authenticationManager) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;

        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        setMaxWidth("400px");
        getStyle().set("margin", "0 auto");

        firstName.setRequired(true);
        firstName.setWidthFull();
        
        lastName.setRequired(true);
        lastName.setWidthFull();
        
        email.setRequired(true);
        email.setWidthFull();
        email.setPlaceholder("email@example.com");
        
        password.setRequired(true);
        password.setWidthFull();
        password.setMinLength(6);
        
        confirmPassword.setRequired(true);
        confirmPassword.setWidthFull();

        Button registerButton = new Button("Zarejestruj sie", e -> register());
        registerButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        registerButton.setWidthFull();

        Anchor loginLink = new Anchor("login", "Masz juz konto? Zaloguj sie");
        loginLink.getStyle().set("margin-top", "10px");

        add(
            new H1("Rejestracja"),
            firstName,
            lastName,
            email,
            password,
            confirmPassword,
            registerButton,
            loginLink
        );
    }

    private void register() {
        if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty() || 
            password.isEmpty() || confirmPassword.isEmpty()) {
            Notification.show("Wypelnij wszystkie pola", 3000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }

        if (!password.getValue().equals(confirmPassword.getValue())) {
            Notification.show("Hasla nie sa identyczne", 3000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }

        if (password.getValue().length() < 6) {
            Notification.show("Haslo musi miec minimum 6 znakow", 3000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }

        try {
            // Rejestracja
            String rawPassword = password.getValue();
            userService.registerUser(
                email.getValue(),
                rawPassword,
                firstName.getValue(),
                lastName.getValue()
            );
            
            // Automatyczne logowanie po rejestracji
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email.getValue(), rawPassword)
            );
            
            // Zapisz w SecurityContext
            SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
            securityContext.setAuthentication(authentication);
            SecurityContextHolder.setContext(securityContext);
            
            // Zapisz w sesji HTTP - to jest kluczowe!
            HttpServletRequest request = VaadinServletRequest.getCurrent().getHttpServletRequest();
            request.getSession().setAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, 
                securityContext
            );
            
            Notification.show("Rejestracja udana! Witaj w sklepie!", 2000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            
            // Pelne przeladowanie strony zeby sesja sie zaktualizowala
            UI.getCurrent().getPage().setLocation("/");
            
        } catch (RuntimeException e) {
            Notification.show(e.getMessage(), 3000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
}
