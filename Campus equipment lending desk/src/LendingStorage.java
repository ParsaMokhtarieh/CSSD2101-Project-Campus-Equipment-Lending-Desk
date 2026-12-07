import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves the items, people, loans and reservations to a text file (lending_data.txt) and loads
 * them back, so the data is still there after the program is closed.
 * Each record is one line with parts separated by commas. A missing value is written as NONE,
 * and commas, backslashes and line breaks inside a value get a backslash in front of them.
 * Saving writes to a temporary file first, so a failed save never damages the old file.
 * Loading checks the whole file first, so a damaged file never leaves the lists half filled.
 */
public class LendingStorage {

    /**
     * The file used for saving and loading unless another path is given.
     */
    public static final Path DEFAULT_FILE = Paths.get("lending_data.txt");

    /**
     * The text written when a value is missing.
     */
    private static final String NONE = "NONE";

    /**
     * Saves all the data to the default file (lending_data.txt).
     * @param items must not be null
     * @param people must not be null
     * @param loans must not be null
     * @param reservations must not be null
     * @throws IOException if the data could not be written (the old save is left alone)
     */
    public static void saveData(List<Item> items, List<Person> people,
                                List<Loan> loans, List<Reservation> reservations) throws IOException {
        saveData(DEFAULT_FILE, items, people, loans, reservations);
    }

    /**
     * Saves all the data to the given file. The data is written to a temporary file first and then
     * moved over the real file, and the temporary file is deleted if the save fails.
     * @param dataFile must not be null; replaced if it already exists
     * @param items must not be null
     * @param people must not be null
     * @param loans must not be null
     * @param reservations must not be null
     * @throws IOException if the data could not be written (the old save is left alone)
     */
    public static void saveData(Path dataFile, List<Item> items, List<Person> people,
                                List<Loan> loans, List<Reservation> reservations) throws IOException {
        Path tempFile = dataFile.resolveSibling(dataFile.getFileName() + ".tmp");

        try (BufferedWriter writer = Files.newBufferedWriter(tempFile, StandardCharsets.UTF_8)) {
            writer.write("# ITEMS");
            writer.newLine();
            for (Item item : items) {
                writeRow(writer, "ITEM", item.getId(), item.getName(), item.getDescription(),
                        item.getStatus(), item.getReservedFor() == null ? null : item.getReservedFor().getId());
            }

            writer.write("# PEOPLE");
            writer.newLine();
            for (Person person : people) {
                writeRow(writer, "PERSON", person.getId(), person.getName());
            }

            writer.write("# LOANS");
            writer.newLine();
            for (Loan loan : loans) {
                writeRow(writer, "LOAN", loan.getItem().getId(), loan.getBorrower().getId(),
                        loan.getLoanDate(), loan.getDueDate(), loan.getReturnedDate());
            }

            writer.write("# RESERVATIONS");
            writer.newLine();
            for (Reservation res : reservations) {
                writeRow(writer, "RESERVATION", res.getItem().getId(), res.getPerson().getId(),
                        res.getReservationDate(), res.getExpirationDate(), res.getStatus());
            }
        } catch (IOException e) {
            deleteQuietly(tempFile);
            throw new IOException("Failed to write temporary data file: " + e.getMessage(), e);
        }

        try {
            Files.move(tempFile, dataFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(tempFile, dataFile, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /**
     * Loads the data from the default file (lending_data.txt) into the four lists.
     * @param items must not be null; cleared and refilled if the file is valid
     * @param people must not be null; cleared and refilled if the file is valid
     * @param loans must not be null; cleared and refilled if the file is valid
     * @param reservations must not be null; cleared and refilled if the file is valid
     * @throws IOException if the file cannot be read or contains invalid data
     */
    public static void loadData(List<Item> items, List<Person> people,
                                List<Loan> loans, List<Reservation> reservations) throws IOException {
        loadData(DEFAULT_FILE, items, people, loans, reservations);
    }

    /**
     * Loads the data from the given file into the four lists. Everything is checked first
     * (no repeated ids, loans and reservations point to real items and people, item status matches
     * its loans). The lists are only changed if the whole file is valid.
     * If the file does not exist, the lists are left as they are.
     * @param dataFile must not be null
     * @param items must not be null; cleared and refilled if the file is valid
     * @param people must not be null; cleared and refilled if the file is valid
     * @param loans must not be null; cleared and refilled if the file is valid
     * @param reservations must not be null; cleared and refilled if the file is valid
     * @throws IOException if the file cannot be read or contains invalid data (the message includes the line number)
     */
    public static void loadData(Path dataFile, List<Item> items, List<Person> people,
                                List<Loan> loans, List<Reservation> reservations) throws IOException {
        if (!Files.exists(dataFile)) {
            return;
        }

        List<String> lines = Files.readAllLines(dataFile, StandardCharsets.UTF_8);

        List<Row> personRows = new ArrayList<>();
        List<Row> itemRows = new ArrayList<>();
        List<Row> loanRows = new ArrayList<>();
        List<Row> reservationRows = new ArrayList<>();

        List<Person> newPeople = new ArrayList<>();
        List<Item> newItems = new ArrayList<>();
        List<Loan> newLoans = new ArrayList<>();
        List<Reservation> newReservations = new ArrayList<>();

        int currentLine = 0;
        try {
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                currentLine = i + 1;
                if (line.isBlank() || line.startsWith("#")) {
                    continue;
                }
                Row row = new Row(currentLine, splitRow(line));
                switch (row.get(0)) {
                    case "PERSON" -> personRows.add(row);
                    case "ITEM" -> itemRows.add(row);
                    case "LOAN" -> loanRows.add(row);
                    case "RESERVATION" -> reservationRows.add(row);
                    default -> throw new IllegalArgumentException("unknown record type '" + row.get(0) + "'");
                }
            }

            for (Row row : personRows) {
                currentLine = row.line();
                requireFields(row, 3);
                Person person = new Person(row.get(1), row.get(2));
                if (findPerson(newPeople, person.getId()) != null) {
                    throw new IllegalArgumentException("duplicate person ID " + person.getId());
                }
                newPeople.add(person);
            }

            for (Row row : itemRows) {
                currentLine = row.line();
                requireFields(row, 6);
                Item item = new Item(row.get(1), row.get(2), row.get(3));
                if (findItem(newItems, item.getId()) != null) {
                    throw new IllegalArgumentException("duplicate equipment ID " + item.getId());
                }
                Item.Status status = Item.Status.valueOf(row.get(4));
                Person owner = isNone(row.get(5)) ? null : requirePerson(newPeople, row.get(5));
                item.restoreState(status, owner);
                newItems.add(item);
            }

            for (Row row : loanRows) {
                currentLine = row.line();
                requireFields(row, 6);
                Item item = requireItem(newItems, row.get(1));
                Person borrower = requirePerson(newPeople, row.get(2));
                LocalDate returned = isNone(row.get(5)) ? null : LocalDate.parse(row.get(5));
                newLoans.add(Loan.restore(item, borrower,
                        LocalDate.parse(row.get(3)), LocalDate.parse(row.get(4)), returned));
            }

            for (Row row : reservationRows) {
                currentLine = row.line();
                requireFields(row, 6);
                Item item = requireItem(newItems, row.get(1));
                Person person = requirePerson(newPeople, row.get(2));
                newReservations.add(Reservation.restore(item, person,
                        LocalDate.parse(row.get(3)), LocalDate.parse(row.get(4)),
                        Reservation.Status.valueOf(row.get(5))));
            }
        } catch (RuntimeException e) {
            throw new IOException("Line " + currentLine + ": " + e.getMessage(), e);
        }

        for (Item item : newItems) {
            long activeLoans = newLoans.stream()
                    .filter(loan -> loan.getItem() == item && loan.isActive())
                    .count();
            if (activeLoans > 1) {
                throw new IOException("Equipment " + item.getId() + " has more than one active loan.");
            }
            if ((item.getStatus() == Item.Status.ON_LOAN) != (activeLoans == 1)) {
                throw new IOException("Equipment " + item.getId() + " has a status that does not match its loans.");
            }
        }
        for (Reservation reservation : newReservations) {
            if (reservation.getStatus() == Reservation.Status.ACTIVE) {
                Item item = reservation.getItem();
                if (item.getStatus() != Item.Status.RESERVED
                        || !reservation.getPerson().equals(item.getReservedFor())) {
                    throw new IOException("An active reservation for equipment " + item.getId()
                            + " does not match the equipment's status.");
                }
            }
        }

        items.clear();
        items.addAll(newItems);
        people.clear();
        people.addAll(newPeople);
        loans.clear();
        loans.addAll(newLoans);
        reservations.clear();
        reservations.addAll(newReservations);
    }

    /**
     * One line of the saved file, split into its parts.
     * @param line the line number in the file, starting at 1
     * @param fields the parts of the line; the first part is the record type
     */
    private record Row(int line, List<String> fields) {

        /**
         * Gets one part of the line.
         * @param index the position of the part, starting at 0
         * @throws IndexOutOfBoundsException if the line has fewer parts
         * @return the text of that part
         */
        String get(int index) {
            return fields.get(index);
        }
    }

    /**
     * Checks that a line has the right number of parts.
     * @param row the line to check
     * @param expected the number of parts the record type must have
     * @throws IllegalArgumentException if the number of parts is different
     */
    private static void requireFields(Row row, int expected) {
        if (row.fields().size() != expected) {
            throw new IllegalArgumentException(
                    "expected " + expected + " fields but found " + row.fields().size());
        }
    }

    /**
     * Tells whether a saved value means "no value". Accepts NONE and the older word null.
     * @param value the saved text
     * @return true if the value means "no value"
     */
    private static boolean isNone(String value) {
        return NONE.equals(value) || "null".equals(value);
    }

    /**
     * Splits a saved line into its parts and removes the backslashes added when saving.
     * A comma ends a part unless it has a backslash in front of it.
     * @param line the saved line
     * @throws IllegalArgumentException if the line ends with a single backslash
     * @return the parts of the line, in order
     */
    private static List<String> splitRow(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '\\') {
                if (i + 1 >= line.length()) {
                    throw new IllegalArgumentException("line ends with a lone backslash");
                }
                char next = line.charAt(++i);
                switch (next) {
                    case 'n' -> current.append('\n');
                    case 'r' -> current.append('\r');
                    default -> current.append(next);
                }
            } else if (c == ',') {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields;
    }

    /**
     * Looks for an item by id, ignoring capital letters.
     * @param items the list to search
     * @param id the id to look for
     * @return the matching item, or null if there is none
     */
    private static Item findItem(List<Item> items, String id) {
        return items.stream().filter(i -> i.getId().equalsIgnoreCase(id)).findFirst().orElse(null);
    }

    /**
     * Looks for a person by id, ignoring capital letters.
     * @param people the list to search
     * @param id the id to look for
     * @return the matching person, or null if there is none
     */
    private static Person findPerson(List<Person> people, String id) {
        return people.stream().filter(p -> p.getId().equalsIgnoreCase(id)).findFirst().orElse(null);
    }

    /**
     * Finds an item by id, or fails because the file is damaged.
     * @param items the list to search
     * @param id the id to look for
     * @throws IllegalArgumentException if no item has that id
     * @return the matching item
     */
    private static Item requireItem(List<Item> items, String id) {
        Item item = findItem(items, id);
        if (item == null) {
            throw new IllegalArgumentException("unknown equipment ID " + id);
        }
        return item;
    }

    /**
     * Finds a person by id, or fails because the file is damaged.
     * @param people the list to search
     * @param id the id to look for
     * @throws IllegalArgumentException if no person has that id
     * @return the matching person
     */
    private static Person requirePerson(List<Person> people, String id) {
        Person person = findPerson(people, id);
        if (person == null) {
            throw new IllegalArgumentException("unknown person ID " + id);
        }
        return person;
    }

    /**
     * Writes one record as one line of the file. A null value is written as NONE.
     * @param writer must not be null
     * @param type the record type, such as ITEM or LOAN
     * @param fields the values to write; null means no value
     * @throws IOException if writing fails
     */
    private static void writeRow(BufferedWriter writer, String type, Object... fields) throws IOException {
        StringBuilder row = new StringBuilder(type);
        for (Object field : fields) {
            row.append(',').append(escape(field == null ? NONE : field.toString()));
        }
        writer.write(row.toString());
        writer.newLine();
    }

    /**
     * Makes a value safe to write in a comma-separated line by putting a backslash in front of
     * backslashes and commas, and replacing line breaks with a backslash and n or r.
     * @param text the value to escape; may be null
     * @return the escaped text, or empty text if text is null
     */
    static String escape(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("\\", "\\\\")
                .replace(",", "\\,")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    /**
     * Deletes a file and ignores any problem, so cleaning up cannot hide the original error.
     * @param path the file to delete
     */
    private static void deleteQuietly(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException ignored) {
        }
    }
}
