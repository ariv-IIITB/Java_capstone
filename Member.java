import java.util.ArrayList;
import java.util.List;

public abstract class Member {
    private final String id;
    private final String name;
    private final List<Loan> loans;

    public Member(String id, String name) {
        this.id = id;
        this.name = name;
        this.loans = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public abstract int getMaxItems();

    public abstract int getLoanPeriod();

    public boolean hasReachedLimit() {
        return loans.size() >= getMaxItems();
    }

    public void addLoan(Loan loan) {
        loans.add(loan);
    }

    public void removeLoan(Loan loan) {
        loans.remove(loan);
    }

    public List<Loan> getLoans() {
        return new ArrayList<>(loans);
    }
}
