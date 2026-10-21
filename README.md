# Recursive-Descent-Parser-and-Scanner
This project is a recursive descent parser and scanner implemented in Java. It will accept a program, parse the input, and generate errors when encountered.

It has:
  18 grammar rules.
  13 reserved words.
  10 operators.
  ";" is a termination statement.
  "," and ":" are variable declarations.
  Identifiers begin with a letter or an underscore, and are followed by any number of letters, digits, or underscores.
  Numbers are integer numbers with a max of 10 digits, or floating points with a max of 10 digits.

### How to Run:
  1. Compile first: ```javac *.java```
  2. Run the parser on an input file: ```java main input.txt```
      - If you do not supply a command line argument for the file name, then you will be prompted in the program to enter it
