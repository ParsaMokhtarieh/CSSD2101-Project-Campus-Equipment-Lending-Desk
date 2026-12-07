
public class Item {

    public enum Status {
        AVAILABLE,
        RESERVED,
        ON_LOAN
    }

    private String id;
    private String name;
    private String description;
    private Status status;
    private Person reservedFor;
    private LoanPolicy loanPolicy;

    // Default constructor uses regular equipment rules.
    public Item(String id, String name, String description) {
        this(id, name, description, new RegularLoanPolicy());
    }

    // Constructor allowing a specific borrowing policy.
    public Item(String id, String name, String description,
                LoanPolicy loanPolicy) {

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Item ID cannot be blank");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Item name cannot be blank");
        }

        if (loanPolicy == null) {
            throw new IllegalArgumentException("Loan policy cannot be null");
        }

        this.id = id.strip();
        this.name = name.strip();
        this.description = description == null ? "" : description.strip();
        this.loanPolicy = loanPolicy;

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

    // Reserves an item for one specific person.
    public void reserve(Person person) {

        if (person == null) {
            throw new IllegalArgumentException("Person cannot be null");
        }

        if (!loanPolicy.canBeBorrowed()) {
            throw new IllegalStateException(
                "This item is reference-only and cannot be reserved"
            );
        }

        if (status != Status.AVAILABLE) {
            throw new IllegalStateException("Item is not available");
        }

        reservedFor = person;
        status = Status.RESERVED;
    }

    // Cancels a reservation belonging to the specified person.
    public void cancelReservation(Person person) {

        if (status != Status.RESERVED || !reservedFor.equals(person)) {
            throw new IllegalStateException(
                "Reservation does not belong to this person"
            );
        }

        reservedFor = null;
        status = Status.AVAILABLE;
    }

    // Allows an available item or its reservation owner to borrow it.
    public void borrow(Person person) {

        if (person == null) {
            throw new IllegalArgumentException("Person cannot be null");
        }

        if (!loanPolicy.canBeBorrowed()) {
            throw new IllegalStateException(
                "This item is reference-only and cannot be borrowed"
            );
        }

        if (status == Status.ON_LOAN) {
            throw new IllegalStateException("Item is already borrowed");
        }

        if (status == Status.RESERVED && !reservedFor.equals(person)) {
            throw new IllegalStateException(
                "Item is reserved for another person"
            );
        }

        reservedFor = null;
        status = Status.ON_LOAN;
    }

    // Returns an item to the available state.
    public void returnItem() {

        if (status != Status.ON_LOAN) {
            throw new IllegalStateException(
                "Item is not currently borrowed"
            );
        }

        status = Status.AVAILABLE;
        reservedFor = null;
    }

    @Override
    public String toString() {
        return "Item ID: " + id
            + " | Name: " + name
            + " | Description: " + description
            + " | Status: " + status
            + " | Policy: " + loanPolicy.getPolicyName();
    }
}
