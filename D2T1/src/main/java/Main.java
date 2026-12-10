import java.util.NoSuchElementException;

public class Main {
    public static void main(String[] args) {
        Repository<String> repo = new Repository<>();

        // Adding valid items
        repo.add(3, "Mango");
        repo.add(1, "Apple");
        repo.add(2, "Banana");

        System.out.println("Sorted list: " + repo.getAllSorted());
        System.out.println("Find ID 2: " + repo.findById(2));
        System.out.println("Size: " + repo.size());

        // Testing bad input: each one should print a clear message
        System.out.println("\n--- Testing wrong input ---");

        try {
            repo.add(-5, "Grapes");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }

        try {
            repo.add(4, null);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }

        try {
            repo.add(1, "Orange");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }

        try {
            repo.add(5, "Apple");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }

        try {
            repo.findById(99);
        } catch (NoSuchElementException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // Removing
        System.out.println("\nRemoved ID 1? " + repo.remove(1));
        System.out.println("Sorted list after remove: " + repo.getAllSorted());
    }
}