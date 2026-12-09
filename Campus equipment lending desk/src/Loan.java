
import java.time.LocalDate;

public class Loan {
    private Item item;
    private Person borrower;
    private LocalDate loanDate;
    private LocalDate dueDate;
    private LocalDate returnedDate;
    private int renewalCount;

    // Automatically calculates the due date using the item's borrowing policy.
    public Loan(Item item, Person borrower, LocalDate loanDate) {
        this(item, borrower, loanDate, calculateDueDate(item, loanDate));
    }

    // Constructor that also validates an explicitly supplied due date.
    public Loan(Item item, Person borrower, LocalDate loanDate, LocalDate dueDate) {
        // Check that the required objects and dates are provided.
        if (item == null || borrower == null) {
            throw new IllegalArgumentException("Item and borrower are required");
        }
        if (loanDate == null || dueDate == null) {
            throw new IllegalArgumentException("Loan dates are required");
        }
        // Make sure the item's policy allows borrowing.
        if (!item.getLoanPolicy().canBeBorrowed()) {
            throw new IllegalStateException("This item cannot be borrowed");
        }
        // The due date must match the number of days allowed by the policy.
        LocalDate expectedDueDate = loanDate.plusDays(item.getLoanPolicy().getLoanPeriodDays());
        if (!dueDate.equals(expectedDueDate)) {
            throw new IllegalArgumentException("Due date does not match the item's loan policy");
        }
        this.item = item;
        this.borrower = borrower;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
        // A new loan has not been returned or renewed yet.
        this.returnedDate = null;
        this.renewalCount = 0;
        // Update the item's status to ON_LOAN.
        item.borrow(borrower);
    }
    // Calculates the due date based on the item's borrowing policy.
    private static LocalDate calculateDueDate(Item item, LocalDate loanDate) {
        if (item == null || loanDate == null) {
            throw new IllegalArgumentException("Item and loan date are required");
        }
        if (!item.getLoanPolicy().canBeBorrowed()) {
            throw new IllegalStateException("This item cannot be borrowed");
        }
        return loanDate.plusDays(item.getLoanPolicy().getLoanPeriodDays());
    }

    // Getter methods provide access to loan information.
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
    public int getRenewalCount() {
        return renewalCount;
    }
    // Checks whether the loan is still active.
    public boolean isActive() {
        return returnedDate == null;
    }
    // Checks whether an active loan has passed its due date.
    public boolean isOverdue(LocalDate today) {
        if (today == null) {
            throw new IllegalArgumentException("Date cannot be null");
        }
        return isActive() && today.isAfter(dueDate);
    }
    // Renews a loan according to its borrowing policy.
    public void renew(LocalDate today) {
        if (today == null) {
            throw new IllegalArgumentException("Date cannot be null");
        }
        // Returned loans cannot be renewed.
        if (!isActive()) {
            throw new IllegalStateException("Cannot renew a returned loan");
        }
        // Check whether the item's policy allows renewals.
        if (!item.getLoanPolicy().canRenew()) {
            throw new IllegalStateException(
                    "This type of equipment cannot be renewed");
        }
        // Overdue loans cannot be renewed.
        if (isOverdue(today)) {
            throw new IllegalStateException("Overdue loans cannot be renewed");
        }
        // Extend the due date and increase the renewal count.
        dueDate = dueDate.plusDays(item.getLoanPolicy().getLoanPeriodDays());
        renewalCount++;
    }
    // Records the return of an item.
    public void returnLoan(LocalDate returnDate) {
        if (returnDate == null) {
            throw new IllegalArgumentException("Return date cannot be null");
        }
        if (!isActive()) {
            throw new IllegalStateException("Loan has already been returned");
        }
        if (returnDate.isBefore(loanDate)) {
            throw new IllegalArgumentException("Return date cannot be before loan date");
        }
        // Make the equipment available again and record its return date.
        item.returnItem();
        returnedDate = returnDate;
    }
    // Displays the loan details in a readable format.
    @Override
    public String toString() {
        return "Item: " + item.getName()+ " | Borrower: " + borrower.getName()+ " | Loan date: " + loanDate+ " | Due date: " + dueDate
            + " | Renewals: " + renewalCount+ " | Returned: " + returnedDate;
    }
}
