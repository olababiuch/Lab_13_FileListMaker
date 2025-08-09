import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    private static ArrayList<String> list = new ArrayList<>();
    private static boolean needsToBeSaved = false;
    private static String currentFileName = null;

    public static void main(String[] args) {

        Scanner in = new Scanner(System.in);
        boolean done = false;

        while (!done) {
            displayMenu();
            String menu = SafeInput.getRegExString(in, "Enter menu choice [O,S,A,D,I,M,C,V,Q]", "^[OoSsAaDdIiMmCcVvQq]$").toUpperCase();

            try {
                switch (menu) {
                    case "O":
                        openList(in);
                        break;

                    case "S":
                        saveList(in);
                        break;

                    case "A":
                        addItem(in);
                        break;

                    case "D":
                        deleteItem(in);
                        break;

                    case "I":
                        insertItem(in);
                        break;

                    case "M":
                        moveItem(in);
                        break;

                    case "C":
                        clearList(in);
                        break;

                    case "V":
                        viewList();
                        break;

                    case "Q":
                        done = quitProgram(in);
                        break;
                }
            } catch (IOException ioe) {
                System.out.println("File error: " + ioe.getMessage());
            }
        }

        System.out.println("Thank you for using FileListMaker.");
        in.close();
    }

    private static void displayMenu() {
        System.out.println("File List Maker Menu");
        System.out.println("O - Open list file");
        System.out.println("S - Save current list");
        System.out.println("A - Add an item");
        System.out.println("D - Delete an item");
        System.out.println("I - Insert an item");
        System.out.println("M - Move an item");
        System.out.println("C - Clear the list");
        System.out.println("V - View the list");
        System.out.println("Q - Quit");
    }

    private static void viewList() {
        System.out.println("\nCurrent List:");
        if (list.isEmpty()) {
            System.out.println("[Empty]");
        } else {
            for (int i = 0; i < list.size(); i++) {
                System.out.printf("%d. %s%n", i + 1, list.get(i));
            }
        }
    }

    private static void addItem(Scanner in) {
        String item = SafeInput.getNonZeroLenString(in, "Enter item to add");
        list.add(item);
        needsToBeSaved = true;
    }

    private static void deleteItem(Scanner in) {
        if (list.isEmpty()) {
            System.out.println("The list is empty; nothing to delete.");
            return;
        }
        viewList();
        int index = SafeInput.getRangedInt(in, "Enter the number of the item to delete", 1, list.size());
        String removed = list.remove(index - 1);
        System.out.println("Removed: " + removed);
        needsToBeSaved = true;
    }

    private static void insertItem(Scanner in) {
        String item = SafeInput.getNonZeroLenString(in, "Enter item to insert");
        int pos = SafeInput.getRangedInt(in, "Enter position to insert at (1 to " + (list.size() + 1) + ")", 1, list.size() + 1);
        list.add(pos - 1, item);
        needsToBeSaved = true;
    }

    private static void moveItem(Scanner in) {
        if (list.size() < 2) {
            System.out.println("Need at least two items to move.");
            return;
        }
        viewList();
        int from = SafeInput.getRangedInt(in, "Enter number of item to move", 1, list.size()) - 1;
        int to = SafeInput.getRangedInt(in, "Enter new position for the item", 1, list.size()) - 1;
        if (from == to) {
            System.out.println("Item is already at that position.");
            return;
        }
        String item = list.remove(from);
        list.add(to, item);
        needsToBeSaved = true;
        System.out.println("Item moved.");
    }

    private static void clearList(Scanner in) {
        if (list.isEmpty()) {
            System.out.println("List is already empty.");
            return;
        }
        boolean confirm = SafeInput.getYNConfirm(in, "Are you sure you want to clear the entire list?");
        if (confirm) {
            list.clear();
            needsToBeSaved = true;
            currentFileName = null;
            System.out.println("List cleared.");
        } else {
            System.out.println("Clear cancelled.");
        }
    }

    private static void openList(Scanner in) throws IOException {
        if (!checkSaveBeforeAction(in)) {
            // User cancelled the open action
            return;
        }
        String fileName = promptFileName(in, "Enter the filename to open");
        // Load file to list
        list = loadFile(fileName);
        currentFileName = fileName;
        needsToBeSaved = false;
        System.out.println("File loaded: " + currentFileName);
    }

    private static void saveList(Scanner in) throws IOException {
        if (currentFileName == null) {
            // Ask for filename first time to save new list
            String fileName = promptFileName(in, "Enter filename to save list as");
            currentFileName = fileName;
        }
        saveFile(currentFileName, list);
        needsToBeSaved = false;
        System.out.println("List saved to " + currentFileName);
    }

    private static boolean quitProgram(Scanner in) throws IOException {
        if (!checkSaveBeforeAction(in)) {
            // User cancelled quitting
            return false;
        }
        boolean confirmQuit = SafeInput.getYNConfirm(in, "Are you sure you want to quit?");
        return confirmQuit;
    }

    /**
     * Prompt the user to save unsaved changes before open or quit
     * Returns true if the operation can proceed, false if canceled
     */
    private static boolean checkSaveBeforeAction(Scanner in) throws IOException {
        if (!needsToBeSaved) return true;

        System.out.println("You have unsaved changes.");
        while (true) {
            System.out.print("Save changes before proceeding? (Y=Yes, N=No, C=Cancel): ");
            String resp = in.nextLine().trim().toUpperCase();
            switch (resp) {
                case "Y":
                    saveList(in);
                    return true;
                case "N":
                    return true;
                case "C":
                    System.out.println("Action cancelled.");
                    return false;
                default:
                    System.out.println("Please enter Y, N, or C.");
            }
        }
    }

    private static String promptFileName(Scanner in, String prompt) {
        String fileName = SafeInput.getNonZeroLenString(in, prompt);
        if (!fileName.toLowerCase().endsWith(".txt")) {
            fileName += ".txt";
        }
        return fileName;
    }

    private static ArrayList<String> loadFile(String filename) throws IOException {
        return new ArrayList<>(Files.readAllLines(Paths.get(filename)));
    }

    private static void saveFile(String filename, ArrayList<String> list) throws IOException {
        Files.write(Paths.get(filename), list);
    }
}