import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * The front desk of the lending system. It handles reserving, borrowing,
 * returning, and finding overdue loans.
 *
 * <p>Each request is checked before anything changes. If a check fails,
 * an exception is thrown and nothing is changed.
 */
public class LendingService {
    private final List<Item> items;
    private final List<Person> people;
    private final List<Loan> loans;
    private final List<Reservation> reservations;

    /**
     * Creates the front desk using the lists the program already keeps.
     *
     * @param items        all equipment
     * @param people       all registered people
     * @param loans        all loan records
     * @param reservations all reservation records
     * @throws NullPointerException if any list is missing
     */
    public LendingService(List<Item> items, List<Person> people,
                          List<Loan> loans, List<Reservation> reservations) {
        this.items = Objects.requireNonNull(items, "Items list cannot be null.");
        this.people = Objects.requireNonNull(people, "People list cannot be null.");
        this.loans = Objects.requireNonNull(loans, "Loans list cannot be null.");
        this.reservations = Objects.requireNonNull(reservations, "Reservations list cannot be null.");
    }

    /**
     * Reserves an available item for a person.
     *
     * @param itemId          the ID of the item to reserve
     * @param personId        the ID of the person reserving it
     * @param reservationDate the day the reservation starts
     * @param expirationDate  the last day the reservation is valid
     * @return the new reservation
     * @throws IllegalArgumentException if the item or person is not found, or the dates are invalid
     * @throws IllegalStateException    if the item is borrowed, or already reserved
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
     * Lets a person borrow an item. If the item is reserved, only the person
     * who reserved it can borrow it, and their reservation is marked as fulfilled.
     *
     * @param itemId   the ID of the item to borrow
     * @param personId the ID of the person borrowing it
     * @param loanDate the day the item is borrowed
     * @param dueDate  the day it must be back (must be after the loan date)
     * @return the new loan
     * @throws IllegalArgumentException if the item or person is not found, the dates are
     *                                  invalid, or the loan date is outside the reservation period
     * @throws IllegalStateException    if the item is already borrowed, or reserved for someone else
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
     * Takes an item back and ends its loan.
     *
     * @param itemId     the ID of the item being returned
     * @param returnDate the day it is returned (cannot be before the loan date)
     * @return the loan that was ended
     * @throws IllegalArgumentException if the item is not found, or the return date is invalid
     * @throws IllegalStateException    if the item is not on loan (for example, returned twice)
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
     * Finds loans that are late.
     *
     * @param today the date to check against
     * @return all open loans whose due date is before today (due today is not late yet)
     * @throws NullPointerException if the date is missing
     */
    public List<Loan> overdueLoans(LocalDate today) {
        Objects.requireNonNull(today, "Date cannot be null.");
        return loans.stream().filter(loan -> loan.isOverdue(today)).toList();
    }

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

    private Loan findActiveLoan(Item item) {
        for (Loan loan : loans) {
            if (loan.getItem() == item && loan.isActive()) {
                return loan;
            }
        }
        return null;
    }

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
