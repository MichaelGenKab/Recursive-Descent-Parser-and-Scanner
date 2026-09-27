import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;


public class theScanner {
    int character;
    char theChar;
    BufferedReader reader;
    int charClass;

    static final int LETTER = 0;
    static final int DIGIT = 1;
    static final int UNKNOWN = 99;
    static final int EOF = -1;

    public theScanner(String fileName) throws IOException {
        reader = new BufferedReader(new FileReader(fileName));
    }

    public void getChar() {
        try {
            character = reader.read();
        } catch (IOException e) {
            System.out.println("Error while trying to read the file.");
            System.exit(1);
        }

        if (character != EOF) {
            theChar = (char) character;
            //System.out.println("This is theChar " + theChar);

            if (Character.isLetter(theChar)) {
                charClass = LETTER;
            }
            else if (Character.isDigit(theChar)) {
                charClass = DIGIT;
            }
            else {
                charClass = UNKNOWN;
            }
        }
        else {
            charClass = EOF;
        }
    }

    
}