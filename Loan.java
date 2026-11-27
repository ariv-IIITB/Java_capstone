public class Loan {
    private final LibraryItem item;
    private final Member member;
    private final int dueDay;

    public Loan(LibraryItem item, Member member, int borrowedDay) {
        this.item = item;
        this.member = member;
        this.dueDay = borrowedDay + member.getLoanPeriod();
    }

    public LibraryItem getItem() {
        return item;
    }

    public Member getMember() {
        return member;
    }

    public int getDueDay() {
        return dueDay;
    }

    public int daysLate(int today) {
        return Math.max(0, today - dueDay);
    }

    public int fine(int today) {
        // Only Borrowable items can ever have a Loan created in Library.borrow
        return daysLate(today) * ((Borrowable) item).getFinePerDay();
    }
}
