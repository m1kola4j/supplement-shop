# Supplement Shop

Sklep internetowy z suplementami diety. Aplikacja webowa napisana w Java z wykorzystaniem Spring Boot i Vaadin.

## Technologie

- Java 17
- Spring Boot 3.2
- Vaadin 24 (framework do budowy interfejsu)
- Spring Security (logowanie i autoryzacja)
- Spring Data JPA (dostęp do bazy danych)
- H2 Database (baza danych w pamięci)
- Lombok
- Maven

## Co potrafi aplikacja

Zwykły użytkownik może:
- Zarejestrować się i zalogować
- Przeglądać produkty, filtrować po kategorii i sortować po cenie lub nazwie
- Dodawać produkty do koszyka
- Składać zamówienia z danymi dostawy
- Przeglądać historię swoich zamówień

Administrator dodatkowo może:
- Dodawać, edytować i usuwać produkty
- Zarządzać użytkownikami (zmieniać role, blokować konta)
- Zarządzać zamówieniami (zmieniać statusy)
- Eksportować listę produktów do pliku JSON lub CSV

## Jak uruchomić

Sklonuj repozytorium:

```
git clone https://github.com/m1kola4j/supplement-shop.git
cd supplement-shop
```

Uruchom aplikację:

```
./mvnw spring-boot:run
```

Aplikacja będzie dostępna pod adresem http://localhost:8080

## Konta testowe

Po uruchomieniu aplikacji można zalogować się na jedno z kont testowych:

- Administrator: admin@shop.pl / admin123
- Użytkownik: jan@kowalski.pl / user123

## Struktura projektu

```
src/main/java/org/example/supplementshop/
  config/       - konfiguracja Spring Security i dane testowe
  model/        - encje JPA (User, Product, Order, OrderItem)
  repository/   - repozytoria do komunikacji z bazą
  service/      - logika biznesowa
  ui/           - widoki Vaadin
```

## Testy

Uruchomienie testów:

```
./mvnw test
```

Projekt zawiera testy jednostkowe z użyciem Mockito oraz testy integracyjne z bazą H2.

## Autor

Mikołaj Kozłowski


