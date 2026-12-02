# NYC Restaurant Project

Requires a JDK with Java 11 or newer. Open the repository folder in VS Code and run `main/java/restaurant/Main.java`. Keep the three CSV files in the repository root.

With Maven installed:

```sh
mvn test
mvn compile
java -cp target/classes restaurant.Main
```

Without Maven, compile and run from the repository root:

```sh
mkdir -p out
javac -d out $(find main/java -name '*.java')
java -cp out restaurant.Main
```

## Phase 1

- Fix CSV validation, short-row handling, filename checks, and exception types.
- Use `RestaurantProcessor.getRestaurantInfo` for restaurant information.
- Share inspection searches through `findInspection`.
- Sort restaurant summaries with a lambda.
- Handle invalid menu choices, blank or missing searches, case differences, and ended input.
- Enable the seven restaurant-information tests and add package imports to the supplied tests.

| Package | Classes |
| --- | --- |
| `restaurant` | `Main` |
| `restaurant.ui` | `UI` |
| `restaurant.processor` | `RestaurantProcessor`, `RatingAnalyzer` |
| `restaurant.data` | `InspectionReader`, `RatingReader`, `ZipCodeReader`, `ReviewReader` |
| `restaurant.common` | `Inspection`, `Rating`, `RestaurantSummary`, `Review`, `ZipCode` |

`RatingAnalyzer` and `ReviewReader` are existing classes retained with package and import updates. The supplied tests remain in the default package.
