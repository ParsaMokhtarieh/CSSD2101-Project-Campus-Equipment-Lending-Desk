import java.time.LocalDate;
import java.util.Objects;

public class Loan {

    // The item being borrowed.
    private final Item item;

    // The person responsible for the borrowed item.
    private final Person borrower;

    // The date on which the item was borrowed.
    // It is final because the original loan date should not change.
    private final LocalDate loanDate;

    // The due date may eventually change if renewals are added.
    private LocalDate dueDate;

    // Null means the item has not yet been returned.
    // A date is stored once the return is completed.
    private LocalDate returnedDate;

    // TODO (leave name here: ):
    // Implement different borrowing durations for different
    // equipment types instead of relying on a fixed duration.
    //
    // TODO (leave name here: ):
    // Implement loan renewals.
    // Renewals should check whether a loan is eligible,
    // apply the renewal rules, and update the due date.

    // Constructor creates a new loan record.
    public Loan(Item item,
                Person borrower,
                LocalDate loanDate,
                LocalDate dueDate) {

        // Validate references to prevent incomplete loan records.
        this.item = Objects.requireNonNull(item, "Item cannot be null.");
        this.borrower = Objects.requireNonNull(borrower, "Borrower cannot be null.");
        this.loanDate = Objects.requireNonNull(loanDate, "Loan date cannot be null.");
        this.dueDate = Objects.requireNonNull(dueDate, "Due date cannot be null.");

        // The due date must occur after the borrowing date.
        // Otherwise, the loan would have an invalid time period.
        if (!dueDate.isAfter(loanDate)) {
            throw new IllegalArgumentException("Due date must be after loan date.");
        }

        // This updates the Item object to ON_LOAN.
        // The Item class is responsible for checking whether
        // the item can be borrowed by this person.
        item.borrow(borrower);

        // A new loan has not been returned yet.
        // Therefore, returnedDate starts as null.
        this.returnedDate = null;
    }

    // Getters expose loan information to other parts of the program.
    public Item getItem() {
        return item;
    }

    public Person getBorrower() {
        return borrower;
    }

    public LocalDate getLoanDate() {
        return loanDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnedDate() {
        return returnedDate;
    }

    // A loan is active if no return date has been recorded.
    public boolean isActive() {
        return returnedDate == null;
    }

    // Determines whether the loan is overdue on a particular date.
    public boolean isOverdue(LocalDate today) {

        // A date must be supplied to check overdue status.
        Objects.requireNonNull(today, "Date cannot be null.");

        // A returned loan cannot be overdue anymore.
        // An active loan is overdue when today is later than the due date.
        return isActive() && today.isAfter(dueDate);
    }

    // Records the return of the borrowed item.
    public void returnLoan(LocalDate returnDate) {

        // The return date must be valid.
        Objects.requireNonNull(returnDate, "Return date cannot be null.");

        // Prevent recording a second return for the same loan.
        if (!isActive()) {
            throw new IllegalStateException("Loan has already been returned.");
        }

        // A return cannot logically happen before the item was borrowed.
        if (returnDate.isBefore(loanDate)) {
            throw new IllegalArgumentException("Return date cannot be before loan date.");
        }

        // Tell the Item object to update its own status.
        // This is important because the Loan and Item objects
        // must agree about whether the item is currently borrowed.
        item.returnItem();

        // Record the date of the return.
        // Setting this field means isActive() will now return false.
        returnedDate = returnDate;
    }

    // TODO (leave name here: ):
    // Implement renewLoan(...) when the renewal feature is assigned.
    // This is where the due date could be updated after
    // checking the renewal rules.

    // Displays all important information about this loan.
    @Override
    public String toString() {
        return "Loan{" +
                "item=" + item.getName() +
                ", borrower=" + borrower.getName() +
                ", loanDate=" + loanDate +
                ", dueDate=" + dueDate +
                ", returnedDate=" + returnedDate +
                '}';
    }
}