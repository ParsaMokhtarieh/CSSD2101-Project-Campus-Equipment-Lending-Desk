import java.io.*;
import java.nio.file.*;
import java.util.List;
import java.time.LocalDate;

public class LendingStorage {
    private static final String DATA_FILE = "lending_data.txt";
    private static final String TEMP_FILE = "lending_data.tmp";

    /**
     * Atomically saves all system data to disk.
     * Uses a temporary staging file to ensure data is never left half-written or corrupted.
     */
    public static void saveData(List<Item> items, List<Person> people,
                                List<Loan> loans, List<Reservation> reservations) throws IOException {

        // Step 1: Write data to a temporary file using PrintWriter for println support
        try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(Paths.get(TEMP_FILE)))) {

            // Save Items
            writer.println("# ITEMS");
            for (Item item : items) {
                String reservedId = (item.getReservedFor() != null) ? item.getReservedFor().getId() : "NONE";
                writer.println("ITEM," + item.getId() + "," + escape(item.getName()) + "," +
                        escape(item.getDescription()) + "," + item.getStatus() + "," + reservedId);
            }

            // Save People
            writer.println("# PEOPLE");
            for (Person person : people) {
                writer.println("PERSON," + person.getId() + "," + escape(person.getName()));
            }

            // Save Loans
            writer.println("# LOANS");
            for (Loan loan : loans) {
                writer.println("LOAN," + loan.getItem().getId() + "," + loan.getBorrower().getId() + "," +
                        loan.getLoanDate() + "," + loan.getDueDate() + "," + loan.getReturnedDate());
            }

            // Save Reservations
            writer.println("# RESERVATIONS");
            for (Reservation res : reservations) {
                writer.println("RESERVATION," + res.getItem().getId() + "," + res.getPerson().getId() + "," +
                        res.getReservationDate() + "," + res.getExpirationDate() + "," + res.getStatus());
            }

        } catch (IOException e) {
            throw new IOException("Failed to write temporary data file: " + e.getMessage(), e);
        }

        // Step 2: Atomically replace the main data file with the temporary file
        Path mainPath = Paths.get(DATA_FILE);
        Path tempPath = Paths.get(TEMP_FILE);
        try {
            Files.move(tempPath, mainPath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            Files.move(tempPath, mainPath, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /**
     * Loads system data from disk into the application lists.
     */
    public static void loadData(List<Item> items, List<Person> people,
                                List<Loan> loans, List<Reservation> reservations) throws IOException {
        Path path = Paths.get(DATA_FILE);
        if (!Files.exists(path)) {
            return; // No save file found yet, keep defaults
        }

        List<String> lines = Files.readAllLines(path);
        items.clear();
        people.clear();
        loans.clear();
        reservations.clear();

        for (String line : lines) {
            line = line.strip();
            if (line.isEmpty() || line.startsWith("#")) continue;

            String[] parts = line.split(",", -1);
            if (parts.length == 0) continue;

            switch (parts[0]) {
                case "ITEM" -> items.add(new Item(parts[1], unescape(parts[2]), unescape(parts[3])));
                case "PERSON" -> people.add(new Person(parts[1], unescape(parts[2])));
                case "LOAN" -> {
                    Item item = findItemById(items, parts[1]);
                    Person borrower = findPersonById(people, parts[2]);
                    if (item != null && borrower != null) {
                        Loan loan = new Loan(item, borrower, LocalDate.parse(parts[3]), LocalDate.parse(parts[4]));
                        if (!parts[5].equals("null")) {
                            loan.returnLoan(LocalDate.parse(parts[5]));
                        }
                        loans.add(loan);
                    }
                }
                case "RESERVATION" -> {
                    Item item = findItemById(items, parts[1]);
                    Person person = findPersonById(people, parts[2]);
                    if (item != null && person != null) {
                        reservations.add(new Reservation(item, person, LocalDate.parse(parts[3]), LocalDate.parse(parts[4])));
                    }
                }
            }
        }
    }

    private static Item findItemById(List<Item> items, String id) {
        return items.stream().filter(i -> i.getId().equals(id)).findFirst().orElse(null);
    }

    private static Person findPersonById(List<Person> people, String id) {
        return people.stream().filter(p -> p.getId().equals(id)).findFirst().orElse(null);
    }

    private static String escape(String text) {
        return text == null ? "" : text.replace(",", "\\,");
    }

    private static String unescape(String text) {
        return text == null ? "" : text.replace("\\,", ",");
    }
}
