import java.io.IOException;
import java.util.Scanner;

public class main {
    public static void main(String[] args) {
        Scanner userInputScanner = new Scanner(System.in);
        theScanner myLexScanner = null;
        theParser myParser = null;
        String fileName;

        //Checks to see if the user entered a filename when running the program in command line, otherwise it will prompt for it
        if (args.length > 0) {
            fileName = args[0];
        }
        else {
            System.out.print("Enter the file name with the extension: ");
            fileName = userInputScanner.nextLine();
        }
        //Try and catch for opening the file. The file must be entered such as "tests/input1.txt" or "input1.txt"
        //Creates the scanner object passing the filename as a parameter for the constructor
        try {
            myLexScanner = new theScanner(fileName);
        } catch (IOException e) {
            System.out.println("An error has occurred. " + fileName + " was not able to be opened.");
            System.exit(1);
        }

        //Create the parser, pass it the reference to the same scanner, call program to start the process
        myParser = new theParser(myLexScanner);
        myParser.program();

        userInputScanner.close();
    }

}

