# Theater

Webbapplikation för teaterbokning, byggd med Kotlin, Spring Boot, Thymeleaf och JPA. 
Man väljer en plats (rad och nummer) och får veta om platsen finns och om den är ledig.

## Verktyg och versioner

| Verktyg | Version |
|---|---|
| Java (JDK) | 21 |
| Kotlin | 2.4.21 |
| Spring Boot | 4.2.0 |
| Maven | ingen installation behövs, projektet har Maven Wrapper (`mvnw`) |
| Databas | H2 (filbaserad, följer med som beroende) |

## Starta projektet

1. Starta applikationen:
   - Windows (Git Bash, Linux, macOS): `./mvnw spring-boot:run`
   - Windows (cmd/PowerShell): `mvnw.cmd spring-boot:run`
2. Öppna <http://localhost:8080/> i webbläsaren.

Databasfilen `theater.mv.db` skapas automatiskt i projektmappen vid första starten.

## Lägg in platserna i databasen

Besök <http://localhost:8080/bootstrap> **en gång**. Då skapas alla platser (rad A–O,
plats 1–36, totalt 540 st)
och sparas i databasen med `seatRepository.saveAll()`.

Besöker du adressen igen sparas platserna en gång till, så gör det bara en gång. För att
börja om, stoppa
applikationen och radera filen `theater.mv.db`.

## Testa funktionaliteten

1. Öppna <http://localhost:8080/>.
2. Välj ett platsnummer och en rad i rullistorna.
3. Klicka på **Check availability**.
4. Resultatet visas under formuläret, till exempel:
   `Plats A1 är ledig (Restricted View, 16.50 kr).`

Platsen som saknas kan inte väljas i rullistorna, eftersom de bara innehåller giltiga
platser.
Du kan testa fallet "platsen finns inte" genom att skicka formuläret direkt:

```bash
curl -X POST http://localhost:8080/checkAvailability -d "selectedSeatNum=40" -d "selectedSeatRow=A"
```

Svaret innehåller då `Plats A40 finns inte.`

`BookingService.isSeatFree()` returnerar just nu alltid `true`, så alla platser som finns
visas som lediga.

### Kontrollera databasen

1. Öppna <http://localhost:8080/h2-console>.
2. Fyll i:
   - JDBC URL: `jdbc:h2:file:./theater`
   - User Name: `sa`
   - Password: (lämna tomt)
3. Kör `SELECT * FROM seats;` för att se de sparade platserna.

Stoppa applikationen innan du startar den på nytt om H2-konsolen eller en annan instans
har databasfilen öppen.

