import java.io.*;
import java.util.*;

public class PasswordVault {
    private static final String FILE_NAME = "vault.txt";
    private static final String SECRET_KEY = "mySecretKey"; // Change this
    private static HashMap<String, String> vault = new HashMap<>();

    public static void main(String[] args) {
        loadVault();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n🔐 PASSWORD VAULT");
            System.out.println("1. Add Password");
            System.out.println("2. Retrieve Password");
            System.out.println("3. Delete Entry");
            System.out.println("4. View All Accounts");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine(); // consume newline

            switch (choice) {
                case 1 -> addPassword(sc);
                case 2 -> getPassword(sc);
                case 3 -> deletePassword(sc);
                case 4 -> viewAll();
                case 5 -> {
                    saveVault();
                    System.out.println("Vault saved. Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    private static void addPassword(Scanner sc) {
        System.out.print("Enter account name: ");
        String account = sc.nextLine();
        System.out.print("Enter password: ");
        String password = sc.nextLine();

        vault.put(account, encrypt(password, SECRET_KEY));
        saveVault();
        System.out.println("✅ Password added successfully!");
    }

    private static void getPassword(Scanner sc) {
        System.out.print("Enter account name: ");
        String account = sc.nextLine();

        if (vault.containsKey(account)) {
            String decrypted = decrypt(vault.get(account), SECRET_KEY);
            System.out.println("🔑 Password for " + account + ": " + decrypted);
        } else {
            System.out.println("❌ Account not found!");
        }
    }

    private static void deletePassword(Scanner sc) {
        System.out.print("Enter account name to delete: ");
        String account = sc.nextLine();

        if (vault.remove(account) != null) {
            saveVault();
            System.out.println("🗑️ Entry deleted!");
        } else {
            System.out.println("❌ Account not found!");
        }
    }

    private static void viewAll() {
        if (vault.isEmpty()) {
            System.out.println("📭 Vault is empty.");
            return;
        }
        System.out.println("🗂️ Stored Accounts:");
        for (String acc : vault.keySet()) {
            System.out.println("- " + acc);
        }
    }

    private static void loadVault() {
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(":", 2);
                if (parts.length == 2)
                    vault.put(parts[0], parts[1]);
            }
        } catch (IOException e) {
            System.out.println("(No existing vault found, creating new one.)");
        }
    }

    private static void saveVault() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (Map.Entry<String, String> entry : vault.entrySet()) {
                bw.write(entry.getKey() + ":" + entry.getValue());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving vault: " + e.getMessage());
        }
    }

    // Basic reversible encryption (for learning purposes only!)
    private static String encrypt(String data, String key) {
        char[] out = new char[data.length()];
        for (int i = 0; i < data.length(); i++) {
            out[i] = (char) (data.charAt(i) ^ key.charAt(i % key.length()));
        }
        return Base64.getEncoder().encodeToString(new String(out).getBytes());
    }

    private static String decrypt(String data, String key) {
        byte[] decoded = Base64.getDecoder().decode(data);
        String decodedStr = new String(decoded);
        char[] out = new char[decodedStr.length()];
        for (int i = 0; i < decodedStr.length(); i++) {
            out[i] = (char) (decodedStr.charAt(i) ^ key.charAt(i % key.length()));
        }
        return new String(out);
    }
}
