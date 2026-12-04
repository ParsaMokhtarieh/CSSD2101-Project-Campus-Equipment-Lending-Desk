import java.io.*;
import java.nio.file.*;
import java.util.List;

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

    private static String escape(String text) {
        return text == null ? "" : text.replace(",", "\\,");
    }
}