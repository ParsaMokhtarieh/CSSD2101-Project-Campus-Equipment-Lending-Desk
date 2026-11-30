import java.time.LocalDate;
import java.util.Objects;

public class Reservation {

    // The reservation status records what happened
    // to the reservation throughout its lifetime.
    public enum Status {
        ACTIVE,       // The reservation is currently valid.
        CANCELLED,    // The reservation was manually cancelled.
        FULFILLED,    // The person borrowed the reserved item.
        EXPIRED       // The reservation passed its expiration date.
    }

    // The equipment being reserved.
    private final Item item;

    // The person who created the reservation.
    private final Person person;

    // The date the reservation was originally created.
    private final LocalDate reservationDate;

    // The last date on which the reservation is valid.
    private final LocalDate expirationDate;

    // The status can change after the reservation is created.
    private Status status;

    // TODO (leave name here: ):
    // Implement a reservation queue.
    // This will allow several people to reserve an item
    // and determine which person has the highest priority.
    //
    // TODO (leave name here: ):
    // Implement automatic reservation expiration.
    // Currently, expiration must be handled explicitly.

    // Constructor creates a reservation for one item and one person.
    public Reservation(Item item,
                       Person person,
                       LocalDate reservationDate,
                       LocalDate expirationDate) {

        // Validate object references to prevent incomplete reservations.
        this.item = Objects.requireNonNull(item, "Item cannot be null.");
        this.person = Objects.requireNonNull(person, "Person cannot be null.");

        // Dates are required to determine the reservation period.
        this.reservationDate = Objects.requireNonNull(
                reservationDate, "Reservation date cannot be null.");

        this.expirationDate = Objects.requireNonNull(
                expirationDate, "Expiration date cannot be null.");

        // The expiration date cannot occur before the reservation begins.
        if (expirationDate.isBefore(reservationDate)) {
            throw new IllegalArgumentException(
                    "Expiration date cannot be before reservation date.");
        }

        // Update the Item object so it knows the equipment
        // is reserved for this person.
        item.reserve(person);

        // Every newly created reservation starts as ACTIVE.
        status = Status.ACTIVE;
    }

    // Getters allow other classes to check the reservation's details.
    public Item getItem() {
        return item;
    }

    public Person getPerson() {
        return person;
    }

    public LocalDate getReservationDate() {
        return reservationDate;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public Status getStatus() {
        return status;
    }

    // Determines whether this reservation is active on a given date.
    public boolean isActive(LocalDate today) {

        // The date must not be null.
        Objects.requireNonNull(today, "Date cannot be null.");

        // A reservation is active if:
        // 1. Its status is ACTIVE.
        // 2. Today is not after its expiration date.
        //
        // This checks expiration but does not automatically
        // change the reservation status to EXPIRED.
        return status == Status.ACTIVE
                && !today.isAfter(expirationDate);
    }

    // Cancels an active reservation.
    public void cancel() {

        // Only active reservations can be cancelled.
        if (status != Status.ACTIVE) {
            throw new IllegalStateException("Reservation is not active.");
        }

        // Update the Item object to release the reservation.
        item.cancelReservation(person);

        // Record the cancellation in this reservation.
        status = Status.CANCELLED;
    }

    // Explicitly expires a reservation when its expiration date passes.
    public void expire(LocalDate today) {

        // A valid date is required for comparison.
        Objects.requireNonNull(today, "Date cannot be null.");

        // Only active reservations that are past their expiration
        // date should be expired.
        if (status == Status.ACTIVE && today.isAfter(expirationDate)) {

            // Release the reserved item so it can be available again.
            item.cancelReservation(person);

            // Record that the reservation has expired.
            status = Status.EXPIRED;
        }
    }

    // Marks a reservation as fulfilled after the person borrows the item.
    public void fulfill(Loan loan) {

        // A reservation cannot be fulfilled without a loan record.
        Objects.requireNonNull(loan, "Loan cannot be null.");

        // Only active reservations can be fulfilled.
        if (status != Status.ACTIVE) {
            throw new IllegalStateException("Reservation is not active.");
        }

        // Confirm the loan involves the item that was reserved.
        if (!loan.getItem().equals(item)) {
            throw new IllegalArgumentException("Loan is for a different item.");
        }

        // Confirm the loan involves the reservation owner.
        if (!loan.getBorrower().equals(person)) {
            throw new IllegalArgumentException("Loan is for a different person.");
        }

        // The loan must happen within the reservation's date range.
        if (loan.getLoanDate().isBefore(reservationDate)
                || loan.getLoanDate().isAfter(expirationDate)) {
            throw new IllegalArgumentException(
                    "Loan date is outside the reservation period.");
        }

        // The item was successfully borrowed by the reservation owner.
        // The reservation is no longer needed.
        status = Status.FULFILLED;
    }

    // TODO (leave name here: ):
    // Add queue-management functionality here when assigned.

    // TODO (leave name here: ):
    // Add automatic expiration checking here when assigned.

    // Returns a readable description of the reservation.
    @Override
    public String toString() {
        return "Reservation{" +
                "item=" + item.getName() +
                ", person=" + person.getName() +
                ", reservationDate=" + reservationDate +
                ", expirationDate=" + expirationDate +
                ", status=" + status +
                '}';
    }
}