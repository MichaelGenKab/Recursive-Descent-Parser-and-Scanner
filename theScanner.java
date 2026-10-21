import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;

public class theScanner {
    private int character;
    private char nextChar;
    private BufferedReader reader;
    private int charClass;
    private int nextToken;
    private int lineNumber = 1;
    private int digitCount;
    private StringBuilder lexeme = new StringBuilder();
    private HashMap<String, Integer> reservedWords = new HashMap<>();

    static final int LETTER = 0;
    static final int DIGIT = 1;
    static final int UNDERSCORE = 2;
    static final int UNKNOWN = 99;
    static final int EOF = -1;

    static final int ID = 10;
    static final int NUMBER = 11;
    static final int ASSIGNMENT = 20;
    static final int LESS_THAN = 30;
    static final int GREATER_THAN = 31;
    static final int EQUALS = 32;
    static final int NOT_EQUALS = 33;
    static final int ADD_OP = 40;
    static final int SUB_OP = 41;
    static final int MULT_OP = 42;
    static final int DIV_OP = 43;
    static final int LEFT_PAREN = 50;
    static final int RIGHT_PAREN = 51;
    static final int COLON = 60;
    static final int COMMA = 61;
    static final int SEMICOLON = 62;

    static final int PROGRAM = 70;
    static final int BEGIN = 71;
    static final int END = 72;
    static final int IF = 73;
    static final int THEN = 74;
    static final int ELSE = 75;
    static final int INPUT = 76;
    static final int OUTPUT = 77;
    static final int INT = 78;
    static final int FLOAT = 79;
    static final int DOUBLE = 80;
    static final int WHILE = 81;
    static final int LOOP = 82;

    public theScanner(String fileName) throws IOException {
        reader = new BufferedReader(new FileReader(fileName));
        reservedWords.put("program", PROGRAM);
        reservedWords.put("begin", BEGIN);
        reservedWords.put("end", END);
        reservedWords.put("if", IF);
        reservedWords.put("then", THEN);
        reservedWords.put("else", ELSE);
        reservedWords.put("input", INPUT);
        reservedWords.put("output", OUTPUT);
        reservedWords.put("int", INT);
        reservedWords.put("float", FLOAT);
        reservedWords.put("double", DOUBLE);
        reservedWords.put("while", WHILE);
        reservedWords.put("loop", LOOP);

        getChar();
    }

    //Reads character by character and assigns a char class based on the character
    private void getChar() {
        try {
            character = reader.read();
        } catch (IOException e) {
            System.out.println("Error while trying to read the file.");
            System.exit(1);
        }

        if (character != EOF) {
            nextChar = (char) character;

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

    //Adds the char to the current lexeme EX: "prog" + "r" when building program lexeme
    private void addChar() {
        lexeme.append(nextChar);
    }

    //Getters
    public int getNextToken() {
        return nextToken;
    }
    public String getLexeme() {
        return lexeme.toString();
    }
    public int getLineNumber() {
        return lineNumber;
    }

    //Skips over whitespace and newlines
    private void getNonBlank() {
        while (Character.isWhitespace(nextChar) && charClass != EOF) {
            
            if (nextChar == '\n') {
                lineNumber++;
            }

            getChar();
        }
    }

    //Checks to see if the lexeme is a reserved word in the hashmap
    public boolean isReserved(String checkLexeme) {
        if (reservedWords.containsKey(checkLexeme)) {
            return true;
        }
        else {
            return false;
        }
    }

    //A method that will add and get more chars, assigning tokens for the operators
    //For assignment :=, not equals <>, and many more
    private int lookup(char symbol) {
        switch(symbol) {
            case ':':
                addChar();
                getChar();
                if (nextChar == '=') {
                    addChar();
                    nextToken = ASSIGNMENT;
                    getChar();
                }
                else {
                    nextToken = COLON;
                }
                break;
            case '<':
                addChar();
                getChar();
                if (nextChar == '>') {
                    addChar();
                    nextToken = NOT_EQUALS;
                    getChar();
                }
                else {
                    nextToken = LESS_THAN;
                }
                break;
            case '>':
                addChar();
                nextToken = GREATER_THAN;
                getChar();
                break;
            case '=':
                addChar();
                nextToken = EQUALS;
                getChar();
                break;
            case '+':
                addChar();
                nextToken = ADD_OP;
                getChar();
                break;
            case '-':
                addChar();
                nextToken = SUB_OP;
                getChar();
                break;
            case '*':
                addChar();
                nextToken = MULT_OP;
                getChar();
                break;
            case '/':
                addChar();
                nextToken = DIV_OP;
                getChar();
                break;
            case '(':
                addChar();
                nextToken = LEFT_PAREN;
                getChar();
                break;
            case ')':
                addChar();
                nextToken = RIGHT_PAREN;
                getChar();
                break;
            case ',':
                addChar();
                nextToken = COMMA;
                getChar();
                break;
            case ';':
                addChar();
                nextToken = SEMICOLON;
                getChar();
                break;
            default:
                System.out.println("ERROR! Illegal symbol " + symbol + " on line " + lineNumber);
                System.exit(1);
                break;
        }
        return nextToken;
    }

    //Method for calling add and getchar to build lexemes, and assign the next token
    //Assigns the next token for identifiers, numbers, unknowns(symbols), and the EOF
    //Ensures all IDs start with a letter or underscore, and all numbers are 10 digits or less
    public int lex() {
        lexeme.setLength(0);
        digitCount = 0;
        getNonBlank();

        switch (charClass) {
            case LETTER:
                addChar();
                getChar();
                while (charClass == LETTER || charClass == DIGIT || charClass == UNDERSCORE) {
                    addChar();
                    getChar();
                }
                if (isReserved(lexeme.toString())) {
                    nextToken = reservedWords.get(lexeme.toString());
                }
                else {
                    nextToken = ID;
                }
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
                addChar();
                digitCount++;
                getChar();
                while (charClass == DIGIT) {
                    addChar();
                    digitCount++;
                    if (digitCount > 10) {
                        System.out.println("ERROR! Illegal number " + lexeme + " exceeds 10 digits on line " + lineNumber);
                        System.exit(1);
                    }
                    getChar();
                }
                if (nextChar == '.') {
                    addChar();
                    getChar();
                    if (charClass != DIGIT) {
                        System.out.println("ERROR! Illegal number " + lexeme + ", expected digits after the . on line " + lineNumber);
                        System.exit(1);
                    }
                    while (charClass == DIGIT) {
                        addChar();
                        digitCount++;
                        if (digitCount > 10) {
                            System.out.println("ERROR! Illegal number " + lexeme + ", exceeds 10 digits on line " + lineNumber);
                            System.exit(1);
                        }
                        getChar();
                    }
                }
                if (charClass == LETTER || charClass == UNDERSCORE) {
                    while (charClass == LETTER || charClass == DIGIT || charClass == UNDERSCORE) {
                        addChar();
                        getChar();
                    }
                    System.out.println("ERROR! Illegal identifier " + lexeme + ", identifiers cannot start with a digit on line " + lineNumber);
                    System.exit(1);
                }
                nextToken = NUMBER;
                break;
            case UNKNOWN:
                lookup(nextChar);
                break;
            case EOF:
                nextToken = EOF;
                lexeme.append("EOF");
                break;
        }
        return nextToken;
    }
}