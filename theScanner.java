import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;


public class theScanner {
    int character;
    char nextChar;
    BufferedReader reader;
    int charClass;
    int token;
    int nextToken;
    StringBuilder lexeme = new StringBuilder();

    static final int LETTER = 0;
    static final int DIGIT = 1;
    static final int UNDERSCORE = 2;
    static final int UNKNOWN = 99;
    static final int EOF = -1;

    static final int ID = 10;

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
            nextChar = (char) character;
            //System.out.println("This is theChar " + theChar);

            if (Character.isLetter(nextChar)) {
                charClass = LETTER;
            }
            else if (Character.isDigit(nextChar)) {
                charClass = DIGIT;
            }
            else if (nextChar == '_') {
                charClass = UNDERSCORE;
            }
            else {
                charClass = UNKNOWN;
            }
        }
        else {
            charClass = EOF;
        }
    }

    public void addChar() {
        lexeme.append(nextChar);
    }

    public void getNonBlank() {
        while (Character.isWhitespace(nextChar)) {
            getChar();
        }
    }

    public boolean isEOF() {
        return false;
    }

    public int lex() {
        lexeme.setLength(0);
        getNonBlank();

        switch (charClass) {
            case LETTER:
                addChar();
                getChar();
                while (charClass == LETTER || charClass == DIGIT || charClass == UNDERSCORE) {
                    addChar();
                    getChar();
                }
                nextToken = ID;
                break;
            case UNDERSCORE:
                addChar();
                getChar();
                while (charClass == LETTER || charClass == DIGIT || charClass == UNDERSCORE) {
                    addChar();
                    getChar();
                }
                nextToken = ID;
                break;
            case DIGIT:
                //code
                break;
            case UNKNOWN:
                //code
                break;
            case EOF:
                //code
                break;
        }

        System.out.printf("Next token is: %d, Next lexeme is %s\n", nextToken, lexeme);
        return nextToken;
    }

    
}