# Svar

## Del 1: Kotlin och Spring Boot

### MainController och Spring MVC

MainController tar emot det som webbläsaren skickar och bestämmer vad som ska hända. Den
pratar med modellen, vyn och de två servicarna.

Med modellen lägger den in ett objekt som sidan kan använda. I homePage skapar jag en
CheckAvailabilityBackingBean och lägger in den med model.addAttribute("bean", bean).

Med vyn är det så att controllern returnerar namnet på HTML-filen, till exempel return
"seatBooking". Då visar Thymeleaf filen seatBooking.html. I den filen används objektet med
th:object="${bean}" och resultatet skrivs ut med th:text="*{result}".

TheaterService och BookingService gör själva jobbet. Controllern frågar TheaterService
efter platsen med find(), och sen frågar den BookingService om platsen är ledig med
isSeatFree().

När man skickar formuläret händer det här:

1. Webbläsaren skickar en POST till /checkAvailability med vald rad och vilket nummer.
2. Spring lägger värdena i CheckAvailabilityBackingBean, för att controllern har
   @ModelAttribute("bean").
3. Controllern anropar theaterService.find() för att hitta platsen.
4. Resultatet sätts med ett when. Finns inte platsen blir det "finns inte", är den ledig
   blir det "ledig", annars "redan bokad".
5. Beanen läggs i modellen igen och sidan seatBooking visas med resultatet.

### Kotlin jämfört med Java

En fördel är nullsäkerhet. I Kotlin måste man säga om en variabel kan vara null. Seat kan
aldrig vara null men Seat? kan vara det, och kompilatorn tvingar mig att hantera det. Då
får jag färre NullPointerException. I projektet returnerar find() en Seat?.

En annan fördel är att man skriver mindre kod. Fälten skrivs direkt i konstruktorn och
getters och setters skapas av sig själva. Hela Seat är bara några rader:

```kotlin
class Seat(
    val seatRow: Char,
    val num: Int,
    val price: BigDecimal,
    val description: String,
    @Id @GeneratedValue var id: Long? = null
)
```

I Java hade jag fått skriva konstruktor, getters och setters själv.

En tredje fördel är att koden blir lättare att läsa. when är enklare än många if-else och
kan ge ett värde direkt. Man kan också skriva in variabler i en text, till exempel "Plats
${seat.seatRow}${seat.num}", och firstOrNull { ... } ersätter en hel for-loop.

Jag kan också ge parametrar ett standardvärde. I Seat är id null från början, så jag kan
skapa en plats utan att skicka med något id.

### Förbättra find()-funktionen

a. Om man använder first { ... } kastar Kotlin ett NoSuchElementException när ingen plats
matchar. Då kraschar anropet och användaren får ett felmeddelande i stället för ett svar.

b. Så här ser den ut när den klarar att platsen inte finns:

```kotlin
fun find(num: Int, row: Char): Seat? {
    return hiddenSeats.firstOrNull { it.num == num && it.seatRow == row }
}
```

firstOrNull ger null om ingen plats hittas, så det blir inget fel.

c. Returtypen är nu Seat? och inte Seat. Alla ställen som anropar find() måste hantera att
svaret kan vara null, annars kompilerar de inte. I projektet är det checkAvailability i
MainController. Där används också isSeatFree(seat), och den kan bara anropas när vi vet
att seat inte är null.

d. Controllern behöver kolla null först:

```kotlin
val seat = theaterService.find(bean.selectedSeatNum, bean.selectedSeatRow)

bean.result = when {
    seat == null -> "Plats ${bean.selectedSeatRow}${bean.selectedSeatNum} finns inte."
    bookingService.isSeatFree(seat) -> "Plats ${seat.seatRow}${seat.num} är ledig (${seat.description}, ${seat.price} kr)."
    else -> "Plats ${seat.seatRow}${seat.num} är redan bokad."
}
```

Efter att första raden i when har kollat seat == null vet Kotlin att seat inte är null i
de andra raderna, så jag kan använda den direkt.

## Del 2: Kotlin JPA

### Seat och SeatRepository

Seat är en entitet, alltså en klass som motsvarar en tabell i databasen. @Entity säger att
klassen ska sparas i databasen och @Table(name = "seats") ger tabellen namnet seats. Varje
fält i klassen blir en kolumn.

SeatRepository är ett interface som ärver JpaRepository<Seat, Long>. Jag skriver ingen kod
i det, för Spring Data skapar klassen åt mig. Jag får färdiga metoder som save, saveAll
och findAll.

När jag anropar en metod i SeatRepository går det vidare till Hibernate. Hibernate gör om
Seat-objektet till SQL, till exempel insert eller select, och skickar det till
H2-databasen. Svaret från databasen görs sen om till Seat-objekt igen. Med ddl-auto=update
skapar Hibernate också tabellen själv.

### Nullsäkerhet i Kotlin och JPA

En variabel som är Int eller String kan aldrig vara null. En variabel som är Int? eller
String? kan vara null. Kompilatorn kollar att jag inte använder en nullable utan att
hantera null först.

Ett databasgenererat id kan behöva vara nullable för att objektet inte finns i databasen
när jag skapar det i koden. Då finns det inget id än. Databasen ger id:t först när
objektet sparas, så innan dess måste det kunna vara null.

Man kan hantera ett värde som kan vara null på flera sätt:

```kotlin
val seat = theaterService.find(5, 'A')

val row = seat?.seatRow                        // null om seat är null
val text = seat?.description ?: "Okänd plats"  // standardvärde om null
```

I projektet returnerar find() en Seat?, och i MainController kollar jag seat == null i
when. Fältet var id: Long? = null i Seat är nullable av samma anledning som ovan.

### Skapa initial data

createInitialData() körs när man öppnar /bootstrap.

Informationen om platserna kommer från theaterService.seats. I TheaterService skapas alla
platser när servicen startar, med två loopar: rad A till O och plats 1 till 36. Det blir
540 platser. Pris och beskrivning kommer från funktionerna getPrice och getDescription.

seatRepository.saveAll() tar hela listan och sparar varje plats i databasen.

Hibernate gör en insert för varje plats och skickar den till H2-databasen. Där sparas den
i tabellen seats i filen theater.mv.db, och varje plats får ett id.

När funktionen anropar homePage(model) skapas en ny CheckAvailabilityBackingBean som läggs
i modellen, och sidan seatBooking returneras. Användaren ser alltså startsidan med
formuläret när platserna har sparats.

```kotlin
@GetMapping("/bootstrap")
fun createInitialData(model: Model): String {
    val seats = theaterService.seats
    seatRepository.saveAll(seats)
    return homePage(model)
}
```

### Hämta platser från databasen

En metod som hämtar alla platser i en viss rad:

```kotlin
interface SeatRepository : JpaRepository<Seat, Long> {
    fun findBySeatRow(seatRow: Char): List<Seat>
}
```

För rad A anropar jag seatRepository.findBySeatRow('A').

Spring Data läser metodnamnet och delar upp det. findBy betyder att den ska hämta, och
SeatRow är ett fält i Seat. Spring gör då en fråga som ungefär betyder select * from seats
where seat_row = ?, och värdet från parametern sätts in. Därför måste namnet i metoden
vara samma som fältnamnet i klassen.

### Vanlig klass eller data class?

En entitet har ett id som ändras när objektet sparas, och Hibernate behöver kunna skapa
och ändra objekten själv. En data class är gjord för enkla värden som inte ändras, så den
passar inte lika bra. En vanlig klass är därför oftast ett bättre val för JPA.

Några saker i data class som kan skapa problem:

1. equals och hashCode skapas av alla fält i konstruktorn, även id. Id:t är null innan
   objektet sparas och får ett värde efteråt, så hashkoden ändras. Då kan objektet
   försvinna eller hittas fel i en HashSet eller HashMap.
2. toString skriver ut alla fält. Om entiteten har relationer till andra entiteter kan det
   bli en oändlig loop, eller så hämtas data från databasen i onödan.
3. Data classes är final som standard. Hibernate vill ibland skapa proxy-objekt som ärver
   från klassen, och det går inte om klassen är final.

### Databasgenererade ID:n

@Id säger att fältet är primärnyckeln, alltså det som identifierar varje rad i tabellen.
@GeneratedValue säger att värdet ska skapas automatiskt, så jag behöver inte sätta id
själv.

Id:t får sitt värde när objektet sparas i databasen, till exempel med save eller saveAll.
Innan dess är det null.

Fältet är Long? med startvärdet null för att ett nytt Seat inte finns i databasen när jag
skapar det i koden, och då finns det inget id att ge. Null betyder att det inte finns
något id än. Om det var en vanlig Long hade jag behövt hitta på ett värde, till exempel 0,
och det kan förväxlas med ett riktigt id. När platsen har sparats sätter Hibernate id:t
till ett riktigt tal.
