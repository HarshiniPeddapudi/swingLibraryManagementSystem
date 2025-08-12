import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        LibraryOperations lib = new LibraryOperations();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== Library Management System ===");
            System.out.println("1. Add Book");
            System.out.println("2. View Books");
            System.out.println("3. Update Book Quantity");
            System.out.println("4. Delete Book");
            System.out.println("5. Search Books");
            System.out.println("6. Exit");
            System.out.print("Choose an option: ");

            int choice = sc.nextInt();
            sc.nextLine();  // consume newline

            switch (choice) {
                case 1:
                    lib.addBook();
                    break;
                case 2:
                    lib.viewBooks();
                    break;
                case 3:
                    lib.updateBookQuantity();
                    break;
                case 4:
                    lib.deleteBook();
                    break;
                case 5:
                    lib.searchBooks();
                    break;
                case 6:
                    lib.closeScanner();
                    sc.close();
                    System.out.println("Goodbye!");
                    System.exit(0);
                    break;
                default:
                    System.out.println("❌ Invalid Option!");
                    break;
            }
        }
    }
}
