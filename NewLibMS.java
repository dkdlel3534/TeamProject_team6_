import java.time.LocalDate;
import java.util.*;

/**
 * 도서관관리시스템 클래스
 *
 * @author (2025320070 복창희)
 * @version (2026.12.09)
 */
public class NewLibMS
{
    private String name;
    private BookDB bookDB;
    private UserDB userDB;
    private LoanDB loanDB;
    private ReturnDB returnDB;

    /**
     * 책을 빌리는 작업을 수행하는 메소드
     *
     * @param bookID 도서 등록번호
     * @param stID 이용자 학번
     */
    public void borrowBook(String bookID, String stID)
    {
        Book book = bookDB.search(bookID);
        User user = userDB.search(stID);

        if (book != null && user != null){
            book.display();
            user.display();
        }
        else{
            System.out.println("책 또는 이용자를 찾을 수 없습니다!");
            return;
        }

        boolean resultBook = book.check();
        boolean resultUser = user.check();

        if(resultBook == false && resultUser == true){
            System.out.println("책 대출불가능! & 이용자 대출가능!");
            return;
        }
        else if ((resultBook == true) && (resultUser == false)){
            System.out.println("책 대출가능! & 이용자 대출불가능!");
            return;
        }
        else if ((resultBook == false) && (resultUser == false)){
            System.out.println("책 대출불가능! & 이용자 대출불가능!");
            return;
        }
        else{
            Loan loan = new Loan(user, book);
            loan.display();
            loanDB.save(bookID, loan);
        }
    }

    /**
     * 새 책을 등록하는 메소드
     *
     * @param bookID 도서 등록번호
     * @param title 도서 제목
     * @param author 도서 작가
     */
    public void registerNewBook(String bookID, String title, String author)
    {
        boolean resultBookID = bookDB.check(bookID);

        if (resultBookID == true) {
            System.out.println("이미 등록된 책입니다!");
            return;
        }
        else{
            Book book = new Book(bookID, title, author);

            bookDB.save(book);

            book.display();
        }
    }

    /**
     * 새 이용자를 등록하는 메소드
     *
     * @param stID 이용자 학번
     * @param name 이용자 이름
     */
    public void registerNewBorrower(String stID, String name)
    {
        boolean resultStID = userDB.check(stID);

        if (resultStID == true) {
            System.out.println("이미 등록된 이용자입니다!");
            return;
        }
        else{
            User user = new User(stID, name);

            userDB.save(user);

            user.display();
        }
    }

    /**
     * 대출한 책을 반납하는 메소드
     *
     * @param bookID 책 등록번호
     */
    public void returnBook(String bookID)
    {
        Book book = bookDB.search(bookID);

        if (book == null) {
            System.out.println("등록되지 않은 도서입니다.");
            return;
        }

        book.display();

        boolean resultBook = book.check();

        if (resultBook) {
            System.out.println("현재 대출 중인 도서가 아닙니다.");
            return;
        }

        Loan loan = loanDB.getLoan(bookID);

        if (loan == null) {
            System.out.println("대출 정보를 찾을 수 없습니다.");
            return;
        }

        LocalDate returnDate = LocalDate.now();
        LocalDate loanDate = loan.getLoanDate();
        boolean resultOverdue = loan.checkOverdue(returnDate);

        User user = loan.user;
        String stID = user.getStID();

        Return returned = new Return(stID, bookID, loanDate, returnDate, resultOverdue);

        returned.display();

        returnDB.save(returned);

        book.disconnect(loan);
        user.disconnect(loan);
        loan.disconnect(book);
        loan.disconnect(user);

        loanDB.delete(bookID);

        System.out.println("도서 반납이 완료되었습니다.");
    }

    /**
     * 대출 가능한 책 목록을 출력하는 메소드
     */
    public void displayBooksForLoan()
    {
        TreeSet<Book> bookSet = bookDB.getBookSet();

        if (bookSet.size() == 0) {
            System.out.println("등록된 책이 없습니다.");
            return;
        }

        for (Book book : bookSet) {
            if (book.check() == true) {
                book.display();
            }
        }
    }

    /**
     * 반납 가능한 책 목록을 출력하는 메소드
     */
    public void displayBooksOnLoan()
    {
        TreeSet<Book> bookSet = bookDB.getBookSet();

        if (bookSet.size() == 0) {
            System.out.println("등록된 책이 없습니다.");
            return;
        }

        for (Book book : bookSet) {
            if (book.check() == false) {
                book.display();
            }
        }
    }

    /**
     * 반납 기록을 바탕으로 책벌레(Bookworm) TOP 5와 베스트셀러(Bestseller) TOP 5를 만드는 메소드
     * (반납 횟수가 많은 순서, 횟수가 같으면 ID가 작은 순서)
     *
     * @return 화면에 표시할 랭킹 결과
     */
    public String displayRanking()
    {
        ArrayList<Return> returnList = returnDB.getReturnList();

        if (returnList.size() == 0) {
            return ">>반납 기록이 없어 랭킹을 표시할 수 없습니다.";
        }

        ArrayList<String> stIDList = new ArrayList<String>();
        ArrayList<Integer> userCountList = new ArrayList<Integer>();
        ArrayList<String> bookIDList = new ArrayList<String>();
        ArrayList<Integer> bookCountList = new ArrayList<Integer>();

        // 1. 반납 기록을 하나씩 보면서 User별, Book별 반납 횟수를 센다
        for (Return returned : returnList) {
            String stID = returned.getStID();
            String bookID = returned.getBookID();

            int userIndex = -1;
            for (int i = 0; i < stIDList.size(); i++) {
                if (stIDList.get(i).equals(stID)) {
                    userIndex = i;
                }
            }
            if (userIndex == -1) {
                stIDList.add(stID);
                userCountList.add(1);
            }
            else {
                userCountList.set(userIndex, userCountList.get(userIndex) + 1);
            }

            int bookIndex = -1;
            for (int i = 0; i < bookIDList.size(); i++) {
                if (bookIDList.get(i).equals(bookID)) {
                    bookIndex = i;
                }
            }
            if (bookIndex == -1) {
                bookIDList.add(bookID);
                bookCountList.add(1);
            }
            else {
                bookCountList.set(bookIndex, bookCountList.get(bookIndex) + 1);
            }
        }

        // 2. 횟수가 가장 많은 User를 찾아 출력하고 지우는 것을 5번 반복한다
        String list = "----- Bookworm TOP 5 -----";

        for (int rank = 1; rank <= 5 && stIDList.size() > 0; rank++) {
            int best = 0;
            for (int i = 1; i < stIDList.size(); i++) {
                int count = userCountList.get(i);
                int bestCount = userCountList.get(best);

                if (count > bestCount) {
                    best = i;
                }
                else if (count == bestCount && stIDList.get(i).compareTo(stIDList.get(best)) < 0) {
                    best = i;
                }
            }

            User user = userDB.search(stIDList.get(best));
            list = list + "\n" + rank + "위 " + stIDList.get(best) + " - " + userCountList.get(best) + "회";

            stIDList.remove(best);
            userCountList.remove(best);
        }

        // 3. 횟수가 가장 많은 Book을 찾아 출력하고 지우는 것을 5번 반복한다
        list = list + "\n----- Bestseller TOP 5 -----";

        for (int rank = 1; rank <= 5 && bookIDList.size() > 0; rank++) {
            int best = 0;
            for (int i = 1; i < bookIDList.size(); i++) {
                int count = bookCountList.get(i);
                int bestCount = bookCountList.get(best);

                if (count > bestCount) {
                    best = i;
                }
                else if (count == bestCount && Integer.parseInt(bookIDList.get(i)) < Integer.parseInt(bookIDList.get(best))) {
                    best = i;
                }
            }

            Book book = bookDB.search(bookIDList.get(best));
            list = list + "\n" + rank + "위 " + bookIDList.get(best) + " - " + bookCountList.get(best) + "회";

            bookIDList.remove(best);
            bookCountList.remove(best);
        }

        return list;
    }
}
