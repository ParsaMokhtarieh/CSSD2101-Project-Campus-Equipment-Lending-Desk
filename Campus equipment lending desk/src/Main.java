import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    // Scanner reads user input from the console.
    private static final Scanner scan = new Scanner(System.in);

    // Lists store all objects while the program is running.
    private static final List<Item> items = new ArrayList<>();
    private static final List<Person> people = new ArrayList<>();
    private static final List<Loan> loans = new ArrayList<>();
    private static final List<Reservation> reservations = new ArrayList<>();

    public static void main(String[] args) {

        // Add sample equipment and people for demonstration.
        addSampleData();

        boolean running = true;

        // Continue showing the menu until the user exits.
        while (running) {
            displayMenu();

            String choice = scan.nextLine().strip();

            // Handle menu selections and display errors instead of crashing.
            try {
                switch (choice) {
                    case "1" -> addItem();
                    case "2" -> addPerson();
                    case "3" -> viewItems();
                    case "4" -> viewPeople();
                    case "5" -> borrowItem();
                    case "6" -> returnItem();
                    case "7" -> reserveItem();
                    case "8" -> cancelReservation();
                    case "9" -> viewLoans();
                    case "10" -> viewReservations();
                    case "11" -> viewOverdueLoans();
                    case "0" -> running = false;
                    default -> System.out.println("Invalid choice.");
                }
            } catch (RuntimeException e) {
                // Validation failures and invalid operations are displayed to the user.
                System.out.println("Error: " + e.getMessage());
            }
        }

        System.out.println("Thank you for using Campus Equipment Lending Desk!");
    }

    // Displays the available application functions.
    private static void displayMenu() {
        System.out.println("\n===== Campus Equipment Lending Desk =====");
        System.out.println("1. Add equipment");
        System.out.println("2. Register person");
        System.out.println("3. View equipment");
        System.out.println("4. View people");
        System.out.println("5. Borrow equipment");
        System.out.println("6. Return equipment");
        System.out.println("7. Reserve equipment");
        System.out.println("8. Cancel reservation");
        System.out.println("9. View loans");
        System.out.println("10. View reservations");
        System.out.println("11. View overdue loans");
        System.out.println("0. Exit");
        System.out.print("Enter choice: ");
    }

    // Creates example data so the program can be tested immediately.
    private static void addSampleData() {
        items.add(new Item("E001", "Laptop", "Dell student laptop"));
        items.add(new Item("E002", "Calculator", "Scientific calculator"));
        items.add(new Item("E003", "Camera", "Digital photography camera"));

        people.add(new Person("S001", "Alex Smith"));
        people.add(new Person("S002", "Jordan Lee"));
    }

    // Adds new equipment after checking that the ID is unique.
    private static void addItem() {
        System.out.print("Equipment ID: ");
        String id = scan.nextLine();

        // Prevent duplicate IDs from identifying different equipment.
        if (findItem(id) != null) {
            throw new IllegalArgumentException("Equipment ID already exists");
        }

        System.out.print("Equipment name: ");
        String name = scan.nextLine();

        System.out.print("Description: ");
        String description = scan.nextLine();

        // The Item constructor validates blank values.
        Item item = new Item(id, name, description);

        items.add(item);

        System.out.println("Equipment added successfully.");
    }

    // Registers a new person in the system.
    private static void addPerson() {
        System.out.print("Person ID: ");
        String id = scan.nextLine();

        // Person IDs must be unique.
        if (findPerson(id) != null) {
            throw new IllegalArgumentException("Person ID already exists");
        }

        System.out.print("Person name: ");
        String name = scan.nextLine();

        // The Person constructor prevents blank names and IDs.
        Person person = new Person(id, name);

        people.add(person);

        System.out.println("Person registered successfully.");
    }

    // Displays all equipment and its current status.
    private static void viewItems() {
        System.out.println("\n--- Equipment Inventory ---");

        if (items.isEmpty()) {
            System.out.println("No equipment registered.");
            return;
        }

        // Display each equipment object using its toString method.
        for (Item item : items) {
            System.out.println(item);
        }
    }

    // Displays all registered people.
    private static void viewPeople() {
        System.out.println("\n--- Registered People ---");

        if (people.isEmpty()) {
            System.out.println("No people registered.");
            return;
        }

        for (Person person : people) {
            System.out.println(person);
        }
    }

    // Creates a loan for a person and an available item.
    private static void borrowItem() {
        System.out.print("Equipment ID: ");
        String itemId = scan.nextLine();

        System.out.print("Person ID: ");
        String personId = scan.nextLine();

        // Look up both objects using their IDs.
        Item item = findItem(itemId);
        Person person = findPerson(personId);

        if (item == null) {
            throw new IllegalArgumentException("Equipment not found");
        }

        if (person == null) {
            throw new IllegalArgumentException("Person not found");
        }

        System.out.print("Loan date (YYYY-MM-DD): ");
        LocalDate loanDate = LocalDate.parse(scan.nextLine());

        System.out.print("Due date (YYYY-MM-DD): ");
        LocalDate dueDate = LocalDate.parse(scan.nextLine());

        // Loan constructor validates dates and availability.
        Loan loan = new Loan(item, person, loanDate, dueDate);

        loans.add(loan);

        // If the person had an active reservation for this item,
        // mark it fulfilled after creating the loan.
        Reservation reservation = findActiveReservation(item, person);

        if (reservation != null) {
            reservation.fulfill(loan);
        }

        System.out.println("Loan created successfully.");
        System.out.println(loan);
    }

    // Returns equipment and updates the loan and item status.
    private static void returnItem() {
        System.out.print("Equipment ID: ");
        String itemId = scan.nextLine();

        // Find an active loan for this item.
        Loan loan = findActiveLoan(itemId);

        if (loan == null) {
            throw new IllegalArgumentException(
                    "No active loan found for this equipment");
        }

        System.out.print("Return date (YYYY-MM-DD): ");
        LocalDate returnDate = LocalDate.parse(scan.nextLine());

        // The Loan method validates the return date and changes item status.
        loan.returnLoan(returnDate);

        System.out.println("Equipment returned successfully.");
    }

    // Creates a reservation for available equipment.
    private static void reserveItem() {
        System.out.print("Equipment ID: ");
        String itemId = scan.nextLine();

        System.out.print("Person ID: ");
        String personId = scan.nextLine();

        Item item = findItem(itemId);
        Person person = findPerson(personId);

        if (item == null) {
            throw new IllegalArgumentException("Equipment not found");
        }

        if (person == null) {
            throw new IllegalArgumentException("Person not found");
        }

        System.out.print("Reservation date (YYYY-MM-DD): ");
        LocalDate reservationDate = LocalDate.parse(scan.nextLine());

        System.out.print("Expiration date (YYYY-MM-DD): ");
        LocalDate expirationDate = LocalDate.parse(scan.nextLine());

        // Reservation constructor validates dates and item availability.
        Reservation reservation = new Reservation(
                item, person, reservationDate, expirationDate);

        reservations.add(reservation);

        System.out.println("Reservation created successfully.");
        System.out.println(reservation);
    }

    // Cancels a reservation using the equipment and person IDs.
    private static void cancelReservation() {
        System.out.print("Equipment ID: ");
        String itemId = scan.nextLine();

        System.out.print("Person ID: ");
        String personId = scan.nextLine();

        Item item = findItem(itemId);
        Person person = findPerson(personId);

        if (item == null || person == null) {
            throw new IllegalArgumentException(
                    "Equipment or person not found");
        }

        // Find the matching active reservation.
        Reservation reservation = findActiveReservation(item, person);

        if (reservation == null) {
            throw new IllegalArgumentException("Active reservation not found");
        }

        reservation.cancel();

        System.out.println("Reservation cancelled successfully.");
    }

    // Displays all loans, including returned loans.
    private static void viewLoans() {
        System.out.println("\n--- Loan Records ---");

        if (loans.isEmpty()) {
            System.out.println("No loans recorded.");
            return;
        }

        for (Loan loan : loans) {
            System.out.println(loan);
        }
    }

    // Displays all reservations, including cancelled and fulfilled ones.
    private static void viewReservations() {
        System.out.println("\n--- Reservation Records ---");

        if (reservations.isEmpty()) {
            System.out.println("No reservations recorded.");
            return;
        }

        for (Reservation reservation : reservations) {
            System.out.println(reservation);
        }
    }

    // Shows loans that are overdue as of today's date.
    private static void viewOverdueLoans() {
        LocalDate today = LocalDate.now();

        System.out.println("\n--- Overdue Loans ---");

        boolean found = false;

        for (Loan loan : loans) {
            if (loan.isOverdue(today)) {
                System.out.println(loan);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No overdue loans.");
        }
    }

    // Searches the equipment list by ID.
    private static Item findItem(String id) {
        for (Item item : items) {
            if (item.getId().equalsIgnoreCase(id.strip())) {
                return item;
            }
        }

        // Null indicates that no matching equipment was found.
        return null;
    }

    // Searches the people list by ID.
    private static Person findPerson(String id) {
        for (Person person : people) {
            if (person.getId().equalsIgnoreCase(id.strip())) {
                return person;
            }
        }

        return null;
    }

    // Finds an active loan associated with the equipment ID.
    private static Loan findActiveLoan(String itemId) {
        for (Loan loan : loans) {
            if (loan.getItem().getId().equalsIgnoreCase(itemId.strip())
                    && loan.isActive()) {
                return loan;
            }
        }

        return null;
    }

    // Finds an active reservation for a specific item and person.
    private static Reservation findActiveReservation(
            Item item, Person person) {

        for (Reservation reservation : reservations) {
            if (reservation.getItem().equals(item)
                    && reservation.getPerson().equals(person)
                    && reservation.getStatus() == Reservation.Status.ACTIVE) {
                return reservation;
            }
        }

        return null;
    }
}