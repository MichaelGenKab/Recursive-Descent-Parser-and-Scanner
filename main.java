import java.io.IOException;
import java.util.Scanner;

public class main {


    public static void main(String[] args) {
        Scanner userInputScanner = new Scanner(System.in);
        theScanner myLexScanner = null;
        String fileName;
        boolean didFileOpen = false;

        while (didFileOpen != true) {
            System.out.print("Enter the file name with the extension: ");
            fileName = userInputScanner.nextLine();
            try {
                myLexScanner = new theScanner(fileName);
                didFileOpen = true;
                System.out.println("File was opened!");
            } catch (IOException e) {
                System.out.println("An error has occurred. " + fileName + " was not able to be opened.");
            }
        }

        myLexScanner.getChar();
        do {
            myLexScanner.lex();
        } while (myLexScanner.isEOF() != true);

        userInputScanner.close();
    }

}

