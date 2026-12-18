**Del 1: Kotlin och Spring Boot**

### 1. MainController och Spring MVC

**Vad är syftet med MainController?**

MainController fungerar som en mellanhand mellan användaren och applikationen. Den tar emot förfrågningar, hanterar
inmatning och bestämmer vilken vy som ska visas.

Vi injicerar även de olika service-delarna i början av MainController via:

```kotlin
class MainController(
    private val theaterService: TheaterService,
    private val bookingService: BookingService,
    private val seatRepository: SeatRepository
)
```

**Model:** Används för att skicka information från controllern till vyn. I min kod används:

```kotlin
model.addAttribute("bean", bean)
```

Det skickar ett `CheckAvailabilityBackingBean`-objekt till HTML-sidan.

**Thymeleaf:** Används för att visa dynamiska HTML-sidor. Exempelvis returnerar `showBookingPage()` `"seatBooking"`,
vilket visar `seatBooking.html`.

**TheaterService och BookingService:** `TheaterService` söker efter platser med `find()`, medan `BookingService`
kontrollerar om en plats är ledig med `isSeatFree()`.

När användaren skickar formuläret anropas `checkAvailability()`. Informationen kopplas till bean-objektet via
`@ModelAttribute`. Därefter söks platsen upp och kontrolleras. Resultatet skickas tillbaka till HTML-sidan via Model.

### 2. Kotlin jämfört med Java

En fördel med Kotlin är nullsäkerheten, vi undviker null-relaterade fel
genom att skilja på nullable och non-nullable variabler. Exempelvis använder vi Seat? i TheaterService.find() eftersom
en plats kanske inte hittas.

Vi får även mindre kod i Kotlin, i många tillfällen kan vi göra samma saker i Kotlin som vi kan i Java
fast med betydligt mindre kod, ett bra exempel på detta är all den boiler plate koden vi blir av mer eftersom vi
inte behöver skriva getters och setters manuellt, Kotlin gör det automatiskt

Kotlin har funktioner som gör koden enklare att skriva och läsa. Exempelvis kan vi använda data class för klasser som
främst lagrar information, så som våran Seat del där vi sparar information om de olika platserna.

### 3. Förbättra find()-funktionen

**a. Vilket problem kan uppstå om platsen inte finns?**

Om funktionen använder `first()` och platsen inte hittas kastas ett undantag (`NoSuchElementException`). Det kan göra
att applikationen får ett fel istället för att hantera situationen.

**b. Skriv om funktionen så att den kan hantera situationen.**

Jag använder `find()` istället för `first()`. Skillnaden är att `find()` returnerar `null` om ingen plats hittas.

```kotlin
fun find(num: Int, row: Char): Seat? {
    return hiddenSeats.find {
        it.num == num && it.seatRow == row
    }
}
```

**c. Vilka andra delar av koden påverkas?**

Eftersom funktionen nu kan returnera `null` måste koden som använder funktionen kontrollera om en plats faktiskt
hittades innan den används.

**d. Uppdaterad kod i MainController**

I MainController kontrollerar jag om `seat` inte är null innan jag kontrollerar om platsen är ledig. Om platsen inte
hittas visas istället ett meddelande.

```kotlin
if (seat != null) {
    if (bookingService.isSeatFree(seat)) {
        bean.result = "Platsen är ledig!"
    } else {
        bean.result = "Platsen är redan bokad!"
    }
} else {
    bean.result = "Platsen kunde inte hittas!"
}
```

**Del 2: Kotlin JPA övningar**

### 1. Seat och SeatRepository

`Seat` är en JPA-entitet som representerar en plats i teatern. Den innehåller information om platsen, exempelvis rad,
nummer, pris och beskrivning. Med `@Entity` vet JPA att klassen ska kopplas till en tabell i databasen.

`SeatRepository` används för att kommunicera med databasen, exempelvis för att spara och hämta platser.

Hibernate fungerar som en mellanhand mellan objekten i Kotlin och databasen. Det ser till att information från `Seat`
kan sparas som rader i databasen och hämtas tillbaka som objekt.

### 2. Nullsäkerhet i Kotlin och JPA

En non-nullable variabel får inte innehålla null, medan en nullable variabel får göra det. För att tillåta null skriver
man ett frågetecken efter datatypen, exempelvis Long?.

Eftersom en ny plats inte har fått något ID innan den sparas i databasen kan ID:t behöva vara nullable i JPA

Om ett värde kan vara null kan man kontrollera det med exempelvis en if-sats innan man använder det. I projektets
MainController kontrollerar vi om seat != null innan vi försöker kontrollera om platsen är ledig.

### 3. Skapa initial data

```kotlin
@GetMapping("/bootstrap")
fun createInitialData(model: Model): String {

    val seats = theaterService.findAll()

    seatRepository.saveAll(seats)

    return showBookingPage(model)
}
```

Funktionen createInitialData() används för att spara teaterns platser i databasen.

Först hämtas alla platser från Theater Service med findAll(), därefter sparas dem med hjälp av repositoryn till
databasen.

Till sist anropas showBookingPage(model), vilket visar bokningssidan igen.

### 4. Hämta platser från databasen

```kotlin
fun findBySeatRow(seatRow: Char): List<Seat>
```

Här är ett exempel på en metod som alla platser i en viss rad, om man anropar alla platser i rad A
så får vi alla de platserna med hjälp av seatRow: Char.

Spring Data JPA vet vilken fråga som ska köras genom att läsa metodens namn. findBy betyder att vi vill hämta
information och SeatRow anger vilken egenskap vi vill söka efter. Spring Data JPA skapar sedan automatiskt frågan som
hämtar platserna från databasen.

### 5. Vanlig klass eller data class?

En vanlig Kotlin-klass är ofta ett bättre val för JPA-entiteter eftersom JPA behöver kunna hantera objektens identitet
och relationer på ett korrekt sätt.

En `data class` har automatiskt genererade funktioner som kan skapa problem:

- `equals()` och `hashCode()` baseras på klassens egenskaper. Det kan bli problem när egenskaper ändras eller när JPA
  hanterar objekten.
- `copy()` kan skapa kopior av entiteter som får samma ID som originalet, vilket kan skapa förvirring kring objektens
  identitet.

### 6.

@Id markerar vilket fält som är entitetens unika ID. @GeneratedValue gör att ID:t skapas automatiskt när platsen sparas
i databasen.

ID:t får alltså sitt värde när entiteten sparas. Innan dess har platsen inget ID.

ID-fältet deklareras som Long? eftersom det måste kunna vara null innan databasen har skapat ett ID. När platsen sparas
får fältet sedan sitt automatiskt genererade värde.