public class Main {
    public static void main(String[] args) {
        LibraryService service = new LibraryService();
        service.add(new Book("B1", "Clean Code", "Robert C. Martin"));
        service.add(new Dvd("D1", "Interstellar"));

        System.out.println("Borrow B1: " + service.borrow("B1"));
        System.out.println("Borrow B1 again: " + service.borrow("B1"));
        System.out.println("Borrow unknown id: " + service.borrow("X9"));
        System.out.println("Borrow D1: " + service.borrow("D1"));
        System.out.println("B1 late fee (3 days): Rs " + service.giveBack("B1", 3));
        System.out.println("D1 late fee (3 days): Rs " + service.giveBack("D1", 3));
    }
}
