import java.util.Objects;

public class Item {

    // Status represents the current state of the equipment.
    // An item can only be in one of these states at a time.
    public enum Status {
        AVAILABLE,  // The item is not borrowed or reserved.
        RESERVED,  // The item is held for a specific person.
        ON_LOAN    // The item is currently borrowed.
    }

    private final String id;
    private final String name;
    private final String description;

    // These fields can change because the equipment's state changes
    // whenever it is reserved, borrowed, or returned.
    private Status status;

    // Stores the person who currently has the reservation.
    // This will be null if the item is not reserved.
    private Person reservedFor;

    // TODO (leave name here: ):
    // Add item-specific borrowing policies.
    // Examples:
    // - Equipment with a 14-day borrowing period.
    // - Equipment with a 3-day borrowing period.
    // - Equipment that cannot be borrowed.
    //
    // Do not implement these policies here yet.

    public Item(String id, String name, String description) {    //Creates a new equipment object.
        this.id = validateText(id, "Item ID");
        this.name = validateText(name, "Item name");
        this.description = description == null ? "" : description.strip();
        this.status = Status.AVAILABLE;// Every new item starts out available.
        this.reservedFor = null;// A new item does not have a reservation owner.
    }

    // Helper method used by the constructor to validate text.
    // It prevents null values and strings containing only whitespace.
    private String validateText(String value, String fieldName) {

        // A blank ID or name would make an item difficult
        // to search for or display properly.
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be blank.");
        }

        // strip() removes whitespace at the beginning and end
        // so " Laptop " is stored as "Laptop".
        return value.strip();
    }

    // Getter methods allow other classes to read the fields
    // without giving them direct access to modify them.

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Status getStatus() {
        return status;
    }

    // Allows other classes to check who reserved the item.
    // Returns null if the item has no current reservation.
    public Person getReservedFor() {
        return reservedFor;
    }

    // Reserves an available item for a particular person.
    public void reserve(Person person) {

        // Objects.requireNonNull makes sure that a real person
        // is supplied instead of null.
        Objects.requireNonNull(person, "Person cannot be null.");

        // An item must be available before it can be reserved.
        // This prevents an item that is borrowed or already reserved
        // from being reserved again.
        if (status != Status.AVAILABLE) {
            throw new IllegalStateException("Item is not available for reservation.");
        }

        // Store the person who owns this reservation.
        reservedFor = person;

        // Update the state to reflect that the item is reserved.
        status = Status.RESERVED;
    }

    // Cancels an existing reservation.
    // The person cancelling must be the reservation owner.
    public void cancelReservation(Person person) {

        // Prevent cancellation requests without a person.
        Objects.requireNonNull(person, "Person cannot be null.");

        // Only reserved equipment can have its reservation cancelled.
        if (status != Status.RESERVED) {
            throw new IllegalStateException("Item is not currently reserved.");
        }

        // Prevent one person from cancelling someone else's reservation.
        if (!reservedFor.equals(person)) {
            throw new IllegalStateException("This reservation belongs to another person.");
        }

        // The reservation is removed.
        reservedFor = null;

        // The item becomes available again.
        status = Status.AVAILABLE;
    }

    // Changes the item from available/reserved to being borrowed.
    public void borrow(Person person) {

        // A loan must always have a valid borrower.
        Objects.requireNonNull(person, "Person cannot be null.");

        // Prevent a second person from borrowing an item
        // that is already out on loan.
        if (status == Status.ON_LOAN) {
            throw new IllegalStateException("Item is already borrowed.");
        }

        // If an item is reserved, only its reservation owner
        // should be permitted to borrow it.
        if (status == Status.RESERVED && !reservedFor.equals(person)) {
            throw new IllegalStateException("Item is reserved for another person.");
        }

        // Once borrowed, the reservation is no longer needed.
        // The item is now considered to be on loan.
        status = Status.ON_LOAN;
        reservedFor = null;
    }

    // Changes the item back to available after a loan ends.
    public void returnItem() {

        // Prevent an item from being returned if it was never borrowed.
        if (status != Status.ON_LOAN) {
            throw new IllegalStateException("Item is not currently on loan.");
        }

        // Update the item's status after a successful return.
        status = Status.AVAILABLE;
    }

    // TODO (leave name here: ):
    // Add methods for item-specific borrowing restrictions
    // when the borrowing-policy feature is implemented.

    // toString() creates a readable representation of the object.
    // It is used when printing items in the console.
    @Override
    public String toString() {
        return "Item{" + "id='" + id + '\'' + ", name='" + name + '\'' + ", description='" + description + '\'' + ", status=" + status + '}';
    }
}