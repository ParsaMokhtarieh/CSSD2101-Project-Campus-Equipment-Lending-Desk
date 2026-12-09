public class Item {
    public enum Status {    // Defines the three possible states an equipment item can have.
        AVAILABLE,// AVAILABLE: The item can be borrowed or reserved.
        RESERVED, // RESERVED: The item is being held for a specific person.
        ON_LOAN// ON_LOAN: The item has already been borrowed by someone.
    }
    private String id;
    private String name;
    private String description;
    private Status status;// Tracks the item's current borrowing status.
    private Person reservedFor;// Stores the person who reserved the item.
    private LoanPolicy loanPolicy;// Stores the rules that determine whether and how this item can be borrowed.This is null when nobody has reserved it.

    // This allows ordinary equipment to be created without specifying a policy.
    public Item(String id, String name, String description) {
        this(id, name, description, new RegularLoanPolicy());
    }
    // For example, an item could use a short-term policy or a reference-only policy.
    public Item(String id, String name, String description, LoanPolicy loanPolicy) {
        // Check that the ID exists and is not empty or just whitespace.
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Item ID cannot be blank");
        }
        // Every item must have a name so it can be identified in the system.
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Item name cannot be blank");
        }
        // Every item must have a valid policy to determine its borrowing rules.
        if (loanPolicy == null) {
            throw new IllegalArgumentException("Loan policy cannot be null");
        }
        // strip() removes unnecessary spaces from the beginning and end.
        this.id = id.strip();
        this.name = name.strip();
        this.description = description == null ? "" : description.strip();// A missing description is treated as an empty string.
        // Store the borrowing policy selected for this item.
        this.loanPolicy = loanPolicy;
        // New equipment starts as available and has no reservation.
        this.status = Status.AVAILABLE;
        this.reservedFor = null;
    }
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

    public Person getReservedFor() {
        return reservedFor;
    }

    public LoanPolicy getLoanPolicy() {
        return loanPolicy;
    }
    public void reserve(Person person) {// Reserves an item for one specific person.
        // A reservation must always have a valid person.
        if (person == null) {
            throw new IllegalArgumentException("Person cannot be null");
        }
        // Some items, such as reference-only equipment, cannot be reserved.
        if (!loanPolicy.canBeBorrowed()) {
            throw new IllegalStateException("This item is reference-only and cannot be reserved");
        }
        // Only available items can receive a new reservation.
        if (status != Status.AVAILABLE) {
            throw new IllegalStateException("Item is not available");
        }
        // Remembers who reserved the item and update its status.
        reservedFor = person;
        status = Status.RESERVED;
    }

    // Cancels a reservation belonging to the specified person.
    public void cancelReservation(Person person) {
        // Check that the item is reserved and that the correct person
        // is attempting to cancel the reservation.
        if (status != Status.RESERVED || !reservedFor.equals(person)) {
            throw new IllegalStateException(
                "Reservation does not belong to this person"
            );
        }
        // Clear the reservation information and make the item available again.
        reservedFor = null;
        status = Status.AVAILABLE;
    }
    // Allows an available item or its reservation owner to borrow it.
    public void borrow(Person person) {
        // A valid person must be provided when borrowing equipment.
        if (person == null) {
            throw new IllegalArgumentException("Person cannot be null");
        }
        // Reference-only items are not allowed to leave the equipment area.
        if (!loanPolicy.canBeBorrowed()) {
            throw new IllegalStateException("This item is reference-only and cannot be borrowed");
        }
        // Prevents two people from borrowing the same item at the same time.
        if (status == Status.ON_LOAN) {
            throw new IllegalStateException("Item is already borrowed");
        }

        // If someone reserved the item, only that person can borrow it.
        if (status == Status.RESERVED && !reservedFor.equals(person)) {
            throw new IllegalStateException("Item is reserved for another person");
        }
        // Remove reservation information because the item is now borrowed.
        reservedFor = null;
        // Update the item's status to show that it is currently on loan.
        status = Status.ON_LOAN;
    }
    // Returns an item to the available state.
    public void returnItem() {
        // Prevent returning an item that was never borrowed.
        if (status != Status.ON_LOAN) {
            throw new IllegalStateException("Item is not currently borrowed");
        }
        // The item can now be borrowed or reserved by another person.
        status = Status.AVAILABLE;
        reservedFor = null;
    }
    // Provides a readable description of the item.
    // This is useful when displaying equipment in the Main menu.
    @Override
    public String toString() {
        return "Item ID: " + id+ " | Name: " + name + " | Description: " + description+ " | Status: " + status+ " | Policy: " + loanPolicy.getPolicyName();
    }
}
