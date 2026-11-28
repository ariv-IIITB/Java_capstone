import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

public class Library {
    private int today;
    private final Map<String, LibraryItem> items;
    private final Map<String, Member> members;
    private final Map<String, Loan> activeLoans;
    private final Map<String, Queue<Member>> reservations;

    public Library() {
        this.today = 0;
        this.items = new HashMap<>();
        this.members = new HashMap<>();
        this.activeLoans = new HashMap<>();
        this.reservations = new HashMap<>();
    }

    private LibraryItem findItem(String itemId) throws ItemNotFoundException {
        LibraryItem item = items.get(itemId);
        if (item == null) {
            throw new ItemNotFoundException("item " + itemId + " not found");
        }
        return item;
    }

    private Member findMember(String memberId) throws MemberNotFoundException {
        Member member = members.get(memberId);
        if (member == null) {
            throw new MemberNotFoundException("member " + memberId + " not found");
        }
        return member;
    }

    public void addItem(LibraryItem item) {
        items.put(item.getId(), item);
    }

    public void addMember(Member member) {
        members.put(member.getId(), member);
    }

    public Loan borrow(String memberId, String itemId) throws LibraryException {
        LibraryItem item = findItem(itemId);
        Member member = findMember(memberId);

        if (!(item instanceof Borrowable)) {
            throw new ItemNotAvailableException(itemId + " cannot be borrowed");
        }
        if (activeLoans.containsKey(itemId)) {
            throw new ItemNotAvailableException(itemId + " is on loan");
        }
        if (member.hasReachedLimit()) {
            throw new BorrowLimitExceededException(memberId + " has reached the limit of " + member.getMaxItems());
        }

        Loan loan = new Loan(item, member, today);
        activeLoans.put(itemId, loan);
        member.addLoan(loan);

        // If this member had a pending reservation for the item, clear it once borrowed
        Queue<Member> q = reservations.get(itemId);
        if (q != null) {
            q.remove(member);
            if (q.isEmpty()) {
                reservations.remove(itemId);
            }
        }
        return loan;
    }

    public ReturnResult returnItem(String itemId) throws LibraryException {
        LibraryItem item = findItem(itemId);
        Loan loan = activeLoans.remove(itemId);
        if (loan == null) {
            throw new ItemNotOnLoanException(itemId + " is not on loan");
        }

        int fine = loan.fine(today);
        loan.getMember().removeLoan(loan);

        Loan issuedTo = null;
        Queue<Member> q = reservations.get(itemId);
        if (q != null) {
            Iterator<Member> it = q.iterator();
            while (it.hasNext()) {
                Member waiting = it.next();
                if (!waiting.hasReachedLimit()) {
                    it.remove();
                    issuedTo = new Loan(item, waiting, today);
                    activeLoans.put(itemId, issuedTo);
                    waiting.addLoan(issuedTo);
                    break;
                }
                // Members at their limit stay in the queue for later
            }
            if (q.isEmpty()) {
                reservations.remove(itemId);
            }
        }

        return new ReturnResult(fine, issuedTo);
    }

    public void reserve(String memberId, String itemId) throws LibraryException {
        LibraryItem item = findItem(itemId);
        Member member = findMember(memberId);

        if (!(item instanceof Borrowable)) {
            throw new ItemNotAvailableException(itemId + " cannot be borrowed");
        }
        Loan current = activeLoans.get(itemId);
        if (current == null) {
            throw new ReservationNotAllowedException(itemId + " is available");
        }
        if (current.getMember().getId().equals(memberId)) {
            throw new ReservationNotAllowedException(memberId + " already has " + itemId);
        }

        Queue<Member> q = reservations.get(itemId);
        if (q == null) {
            q = new LinkedList<>();
            reservations.put(itemId, q);
        }
        for (Member m : q) {
            if (m.getId().equals(memberId)) {
                throw new ReservationNotAllowedException(memberId + " already reserved " + itemId);
            }
        }
        q.add(member);
    }

    public int advance(int days) {
        today += days;
        return today;
    }

    public int getToday() {
        return today;
    }

    public Loan getActiveLoan(String itemId) {
        return activeLoans.get(itemId);
    }

    public List<LibraryItem> search(String text) {
        String query = text.toLowerCase();
        List<LibraryItem> result = new ArrayList<>();
        for (LibraryItem item : items.values()) {
            if (item.getTitle().toLowerCase().contains(query)) {
                result.add(item);
            }
        }
        result.sort(Comparator.comparing(LibraryItem::getTitle).thenComparing(LibraryItem::getId));
        return result;
    }

    public List<Loan> loansOf(String memberId) throws MemberNotFoundException {
        Member member = findMember(memberId);
        List<Loan> result = member.getLoans();
        result.sort(Comparator.comparingInt(Loan::getDueDay)
                .thenComparing(loan -> loan.getItem().getId()));
        return result;
    }

    public List<Loan> overdue() {
        List<Loan> result = new ArrayList<>();
        for (Loan loan : activeLoans.values()) {
            if (loan.daysLate(today) > 0) {
                result.add(loan);
            }
        }
        result.sort(Comparator.comparingInt((Loan loan) -> loan.daysLate(today))
                .reversed()
                .thenComparing(loan -> loan.getItem().getId()));
        return result;
    }

    public List<LibraryItem> inventory() {
        List<LibraryItem> result = new ArrayList<>(items.values());
        result.sort(Comparator.comparing(LibraryItem::getId));
        return result;
    }
}
