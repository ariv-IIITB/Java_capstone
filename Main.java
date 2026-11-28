import java.util.List;
import java.util.Scanner;

public class Main {
    private final Library library = new Library();

    public static void main(String[] args) {
        Main app = new Main();
        Scanner sc = new Scanner(System.in);
        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }
            try {
                app.execute(line);
            } catch (LibraryException e) {
                System.out.println("ERROR " + e.getMessage());
            }
        }
        sc.close();
    }

    private void execute(String line) throws LibraryException {
        String[] p = line.split("\\|", -1);
        for (int i = 0; i < p.length; i++) {
            p[i] = p[i].trim();
        }
        switch (p[0].toUpperCase()) {
            case "ADD_BOOK" -> {
                library.addItem(new Book(p[1], p[2], p[3]));
                System.out.println("OK");
            }
            case "ADD_MAGAZINE" -> {
                library.addItem(new Magazine(p[1], p[2], p[3]));
                System.out.println("OK");
            }
            case "ADD_REFERENCE" -> {
                library.addItem(new ReferenceBook(p[1], p[2], p[3]));
                System.out.println("OK");
            }
            case "ADD_MEMBER" -> {
                Member m = switch (p[3].toUpperCase()) {
                    case "STUDENT" -> new Student(p[1], p[2]);
                    case "STAFF" -> new Staff(p[1], p[2]);
                    case "FACULTY" -> new Faculty(p[1], p[2]);
                    default -> null;
                };
                if (m != null) {
                    library.addMember(m);
                    System.out.println("OK");
                }
            }
            case "BORROW" -> {
                Loan loan = library.borrow(p[1], p[2]);
                System.out.println("OK due on day " + loan.getDueDay());
            }
            case "RETURN" -> {
                ReturnResult res = library.returnItem(p[1]);
                if (res.getIssuedTo() == null) {
                    System.out.println("OK fine " + res.getFine());
                } else {
                    Loan next = res.getIssuedTo();
                    System.out.println("OK fine " + res.getFine()
                            + ", issued to " + next.getMember().getId()
                            + " due on day " + next.getDueDay());
                }
            }
            case "RESERVE" -> {
                library.reserve(p[1], p[2]);
                System.out.println("OK reserved");
            }
            case "ADVANCE" -> {
                int day = library.advance(Integer.parseInt(p[1]));
                System.out.println("OK today is day " + day);
            }
            case "SEARCH" -> {
                List<LibraryItem> items = library.search(p[1]);
                if (items.isEmpty()) {
                    System.out.println("NONE");
                } else {
                    for (LibraryItem item : items) {
                        System.out.println(item.getId() + "|" + item.getType() + "|" + item.getTitle());
                    }
                }
            }
            case "LOANS" -> {
                List<Loan> loans = library.loansOf(p[1]);
                if (loans.isEmpty()) {
                    System.out.println("NONE");
                } else {
                    for (Loan loan : loans) {
                        System.out.println(loan.getItem().getId() + "|" + loan.getItem().getTitle() + "|" + loan.getDueDay());
                    }
                }
            }
            case "OVERDUE" -> {
                List<Loan> loans = library.overdue();
                if (loans.isEmpty()) {
                    System.out.println("NONE");
                } else {
                    int today = library.getToday();
                    for (Loan loan : loans) {
                        System.out.println(loan.getItem().getId() + "|" + loan.getMember().getId()
                                + "|" + loan.daysLate(today) + "|" + loan.fine(today));
                    }
                }
            }
            case "INVENTORY" -> {
                List<LibraryItem> items = library.inventory();
                if (items.isEmpty()) {
                    System.out.println("NONE");
                } else {
                    for (LibraryItem item : items) {
                        String status;
                        if (!(item instanceof Borrowable)) {
                            status = "NOT_BORROWABLE";
                        } else {
                            Loan active = library.getActiveLoan(item.getId());
                            status = (active != null) ? "ON_LOAN|" + active.getMember().getId() : "AVAILABLE";
                        }
                        System.out.println(item.getId() + "|" + item.getType() + "|" + status);
                    }
                }
            }
        }
    }
}
