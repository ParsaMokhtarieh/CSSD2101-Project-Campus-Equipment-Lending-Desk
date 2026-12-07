import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * The front desk of the lending system. It reserves items, lends them out, takes them back,
 * and finds loans that are overdue. It works on the lists of items, people, loans and
 * reservations it is given, and checks each request before it changes anything.
 */
public class LendingService {
    private final List<Item> items;
    private final List<Person> people;
    private final List<Loan> loans;
    private final List<Reservation> reservations;

    /**
     * Creates the front desk using the program's four lists. The lists are shared, not copied.
     * @param items must not be null
     * @param people must not be null
     * @param loans must not be null
     * @param reservations must not be null
     * @throws NullPointerException if any list is null
     */
    public LendingService(List<Item> items, List<Person> people,
                          List<Loan> loans, List<Reservation> reservations) {
        this.items = Objects.requireNonNull(items, "Items list cannot be null.");
        this.people = Objects.requireNonNull(people, "People list cannot be null.");
        this.loans = Objects.requireNonNull(loans, "Loans list cannot be null.");
        this.reservations = Objects.requireNonNull(reservations, "Reservations list cannot be null.");
    }

    /**
     * Reserves an available item for a person so no one else can borrow it.
     * @param itemId must not be blank and must match an existing item
     * @param personId must not be blank and must match an existing person
     * @param reservationDate must not be null
     * @param expirationDate must not be null or before reservationDate
     * @throws NullPointerException if reservationDate or expirationDate is null
     * @throws IllegalArgumentException if an id is blank or not found, or expirationDate is before reservationDate
     * @throws IllegalStateException if the item is already borrowed or reserved
     * @return the new reservation, with status ACTIVE (the item becomes RESERVED)
     */
    public Reservation reserve(String itemId, String personId,
                               LocalDate reservationDate, LocalDate expirationDate) {
        Item item = requireItem(itemId);
        Person person = requirePerson(personId);

        if (item.getStatus() != Item.Status.AVAILABLE) {
            Loan activeLoan = findActiveLoan(item);
            if (activeLoan != null && activeLoan.getBorrower().equals(person)) {
                throw new IllegalStateException("This person already has the item on loan.");
            }
            if (person.equals(item.getReservedFor())) {
                throw new IllegalStateException("This person has already reserved the item.");
            }
            throw new IllegalStateException("Item is not available for reservation.");
        }

        Reservation reservation = new Reservation(item, person, reservationDate, expirationDate);
        reservations.add(reservation);
        return reservation;
    }

    /**
     * Lets a person borrow an item. If the item is reserved, only the person who reserved it can
     * borrow it, and that reservation is marked FULFILLED. Nothing changes if a check fails.
     * @param itemId must not be blank and must match an existing item
     * @param personId must not be blank and must match an existing person
     * @param loanDate must not be null, and must be inside the reservation dates if the item was reserved
     * @param dueDate must not be null and must be after loanDate
     * @throws NullPointerException if loanDate or dueDate is null
     * @throws IllegalArgumentException if an id is blank or not found, dueDate is not after loanDate,
     * or loanDate is outside the reservation dates
     * @throws IllegalStateException if the item is already borrowed or is reserved for someone else
     * @return the new loan (the item becomes ON_LOAN)
     */
    public Loan checkOut(String itemId, String personId, LocalDate loanDate, LocalDate dueDate) {
        Item item = requireItem(itemId);
        Person person = requirePerson(personId);
        Objects.requireNonNull(loanDate, "Loan date cannot be null.");
        Objects.requireNonNull(dueDate, "Due date cannot be null.");

        if (item.getStatus() == Item.Status.ON_LOAN) {
            throw new IllegalStateException("Item is already borrowed.");
        }
        if (item.getStatus() == Item.Status.RESERVED && !person.equals(item.getReservedFor())) {
            throw new IllegalStateException("Item is reserved for another person.");
        }

        Reservation reservation = findActiveReservation(item, person);
        if (reservation != null
                && (loanDate.isBefore(reservation.getReservationDate())
                    || loanDate.isAfter(reservation.getExpirationDate()))) {
            throw new IllegalArgumentException("Loan date is outside the reservation period.");
        }

        Loan loan = new Loan(item, person, loanDate, dueDate);
        loans.add(loan);

        if (reservation != null) {
            reservation.fulfill(loan);
        }
        return loan;
    }

    /**
     * Takes an item back and ends its open loan.
     * @param itemId must not be blank and must match an existing item
     * @param returnDate must not be null or before the loan date
     * @throws NullPointerException if returnDate is null
     * @throws IllegalArgumentException if itemId is blank or not found, or returnDate is before the loan date
     * @throws IllegalStateException if the item is not on loan (for example, it was already returned)
     * @return the loan that was ended (the item becomes AVAILABLE)
     */
    public Loan returnItem(String itemId, LocalDate returnDate) {
        Item item = requireItem(itemId);
        Objects.requireNonNull(returnDate, "Return date cannot be null.");

        Loan loan = findActiveLoan(item);
        if (loan == null) {
            throw new IllegalStateException("Item is not currently on loan.");
        }

        loan.returnLoan(returnDate);
        return loan;
    }

    /**
     * Finds loans that have not been returned and are past their due date.
     * A loan due today is not overdue yet.
     * @param today must not be null
     * @throws NullPointerException if today is null
     * @return a new list of overdue loans, empty if there are none
     */
    public List<Loan> overdueLoans(LocalDate today) {
        Objects.requireNonNull(today, "Date cannot be null.");
        return loans.stream().filter(loan -> loan.isOverdue(today)).toList();
    }

    /**
     * Finds an item by id, ignoring capital letters and extra spaces.
     * @param id must not be blank
     * @throws IllegalArgumentException if id is blank or no item has that id
     * @return the matching item
     */
    private Item requireItem(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Equipment ID cannot be blank.");
        }
        for (Item item : items) {
            if (item.getId().equalsIgnoreCase(id.strip())) {
                return item;
            }
        }
        throw new IllegalArgumentException("Equipment not found");
    }

    /**
     * Finds a person by id, ignoring capital letters and extra spaces.
     * @param id must not be blank
     * @throws IllegalArgumentException if id is blank or no person has that id
     * @return the matching person
     */
    private Person requirePerson(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Person ID cannot be blank.");
        }
        for (Person person : people) {
            if (person.getId().equalsIgnoreCase(id.strip())) {
                return person;
            }
        }
        throw new IllegalArgumentException("Person not found");
    }

    /**
     * Finds the open (not returned) loan on an item.
     * @param item the item to look up
     * @return the open loan, or null if the item is not on loan
     */
    private Loan findActiveLoan(Item item) {
        for (Loan loan : loans) {
            if (loan.getItem() == item && loan.isActive()) {
                return loan;
            }
        }
        return null;
    }

    /**
     * Finds the ACTIVE reservation a person has on an item.
     * @param item the item to look up
     * @param person the person who may have reserved it
     * @return the active reservation, or null if there is none
     */
    private Reservation findActiveReservation(Item item, Person person) {
        for (Reservation reservation : reservations) {
            if (reservation.getItem() == item
                    && reservation.getPerson().equals(person)
                    && reservation.getStatus() == Reservation.Status.ACTIVE) {
                return reservation;
            }
        }
        return null;
    }
}
