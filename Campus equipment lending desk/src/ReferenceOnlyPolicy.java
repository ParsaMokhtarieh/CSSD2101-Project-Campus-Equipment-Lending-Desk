
public class ReferenceOnlyPolicy implements LoanPolicy {

    @Override
    public int getLoanPeriodDays() {
        return 0;
    }

    @Override
    public boolean canBeBorrowed() {
        return false;
    }

    @Override
    public boolean canRenew() {
        return false;
    }

    @Override
    public String getPolicyName() {
        return "Reference Only";
    }
}
