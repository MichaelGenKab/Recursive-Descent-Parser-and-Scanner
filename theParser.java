import java.util.HashSet;

public class theParser {
	private theScanner myLexScanner;
	private HashSet<String> symbolTable = new HashSet<>();
	private int depth;

	public theParser(theScanner scanner) {
		myLexScanner = scanner;
	}
    
	//PROGRAM -> program DECL_SEC begin STMT_SEC end; | program begin STMT_SEC end;
	//The method that starts the whole program. First it checks to see if the first lexeme and token is program, and quits if not
	//Then checks to see if there is a begin token. If not, call DECL_SEC. Then when it is back, verify that begin exists
	//If begin exists, then call STMT_SEC, or else exit.
	//Then at the end of the program it checks to see if the next token is end. If it is not then quit
	//Otherwise if it is end then it consumes it and checks if the next token is a semicolon
	//If it is not then quit, otherwise consume it and read next char, the EOF
	public void program() {
		myLexScanner.lex();
		
		if (myLexScanner.getNextToken() != theScanner.PROGRAM) {
			System.out.println("ERROR! Expected program on line " + myLexScanner.getLineNumber());
			System.exit(1);
		}
		else {
			printDepth("PROGRAM");
			myLexScanner.lex();

			if (myLexScanner.getNextToken() != theScanner.BEGIN) {
				declSec();
			}

			if(myLexScanner.getNextToken() == theScanner.BEGIN) {
				myLexScanner.lex();
				stmtSec();
			}
			else {
				System.out.println("ERROR! Expected begin on line " + myLexScanner.getLineNumber());
				System.exit(1);
			}
		}
		
		if (myLexScanner.getNextToken() == theScanner.END) {
			myLexScanner.lex();
			if (myLexScanner.getNextToken() == theScanner.SEMICOLON) {
				myLexScanner.lex();
			}
			else {
				System.out.println("ERROR! Expected ; on line " + myLexScanner.getLineNumber());
				System.exit(1);
			}
		}
		else {
			System.out.println("ERROR! Expected end on line " + myLexScanner.getLineNumber());
			System.exit(1);
		}
	}

	//DECL_SEC -> DECL | DECL DECL_SEC
	//The method for DECL_SEC. It calls DECL because there must be at least one DECL
	//After DECL completes and consume the semicolon at the end of line, EX: "x,y: int;", it checks to see if there is another ID
	//If there is another ID, recurse and call DECL_SEC again. If begin is detected then we are done with DECL_SEC
	//If it is not an ID or begin, then it must be an invalid token and error out
	private void declSec() {
		depth++;
		printDepth("DECL_SEC");
		decl();

		if (myLexScanner.getNextToken() == theScanner.ID) {
			declSec();
		}
		else if (myLexScanner.getNextToken() == theScanner.BEGIN) {
			depth--;
			return;
		}
		else {
			System.out.println("ERROR! Invalid token on line " + myLexScanner.getLineNumber());
			System.exit(1);
		}
		depth--;
	}

	//DECL -> ID_LIST : TYPE ;
	//The method for DECL. It first calls the ID_LIST specifically for DECL, because it needs to add -
	//identifiers to the symbol table hashset and check for reserved words
	//After it is done checking for all IDs and commas, it checks for the colon. 
	//If no colon then error out, otherwise consume it and verify the type
	//After type returns, check for the semicolon to complete the grammar, otherwise error out
	private void decl() {
		depth++;
		printDepth("DECL");
		declIdList();

		if (myLexScanner.getNextToken() == theScanner.COLON) {
			myLexScanner.lex();
		}
		else {
			System.out.println("ERROR! Expected : on line " + myLexScanner.getLineNumber());
			System.exit(1);
		}
		type();

		if (myLexScanner.getNextToken() == theScanner.SEMICOLON) {
			myLexScanner.lex();
		}
		else {
			System.out.println("ERROR! Expected ; on line " + myLexScanner.getLineNumber());
			System.exit(1);
		}
	}

	//ID_LIST -> ID | ID ID_LIST
	//The method for DECL's ID_LIST. It first checks if the token is not an ID. Then checks to see if it is a reserved word
	//If it is reserved, print the appropriate error. Otherwise, print a different error stating wrong token
	//Then check if the declared identifier already exists in the symbol table. If it does, error out
	//Otherwise if it does not exist in the symbol table, add it, call ID, then check for a comma. If there is a comma, consume it and recurse
	private void declIdList() {
		String lexemeCheck = myLexScanner.getLexeme();
		depth++;
		printDepth("ID_LIST");

		if (myLexScanner.getNextToken() != theScanner.ID) {
			if(myLexScanner.isReserved(lexemeCheck) == true) {
				System.out.println("ERROR! Reserved word cannot be used as an identifier on line " + myLexScanner.getLineNumber());
				System.exit(1);
			}
			System.out.println("ERROR! Invalid token on line " + myLexScanner.getLineNumber());
			System.exit(1);
		}
		
		if (symbolTable.contains(lexemeCheck) == true) {
			System.out.println("ERROR! Invalid redeclaration of an identifier on line " + myLexScanner.getLineNumber());
			System.exit(1);
		}
		symbolTable.add(lexemeCheck);
		id();

		if (myLexScanner.getNextToken() == theScanner.COMMA) {
			myLexScanner.lex();
			declIdList();
		}
		depth--;
	}

	//ID_LIST -> ID | ID ID_LIST
	//The method for base ID_LIST. It first checks if the token is not an ID. Then checks to see if it is a reserved word
	//If it is reserved, print the appropriate error. Otherwise, print a different error stating wrong token
	//Then check if the declared identifier already exists in the symbol table. If it does not, error out
	//Otherwise if it does exist in the symbol table, call ID, then check for a comma. If there is a comma, consume it and recurse
	private void idList() {
		String lexemeCheck = myLexScanner.getLexeme();
		depth++;
		printDepth("ID_LIST");


		if (myLexScanner.getNextToken() != theScanner.ID) {
			if(myLexScanner.isReserved(lexemeCheck) == true) {
				System.out.println("ERROR! Reserved word cannot be used as a identifier on line " + myLexScanner.getLineNumber());
				System.exit(1);
			}
			System.out.println("ERROR! Invalid token on line " + myLexScanner.getLineNumber());
			System.exit(1);
		}
		
		if (symbolTable.contains(lexemeCheck) == false) {
			System.out.println("ERROR! Use of an undeclared identifier on line " + myLexScanner.getLineNumber());
			System.exit(1);
		}

		id();

		if (myLexScanner.getNextToken() == theScanner.COMMA) {
			myLexScanner.lex();
			idList();
		}
		depth--;
	}

	//The method for ID. Consume the ID and continue on
	//IDs are validated for correctness in the scanner following the rule
	//ID -> (_ | a | b | … | z | A | … | Z) (_ | a | b | … | z | A | … | Z | 0 | 1 | … | 9)*
	//Meaning an ID starts with a letter or underscore, followed by any number of letters, numbers, and underscores
	private void id() {
		myLexScanner.lex();
	}

	//TYPE -> int | float | double
	//The method for type. Make sure the type is an int, float, or double, and if it not then error out
	private void type() {
		switch (myLexScanner.getNextToken()) {
			case (theScanner.INT):
			case (theScanner.FLOAT):
			case (theScanner.DOUBLE):
				myLexScanner.lex();
				break;
			default:
				System.out.println("ERROR! Invalid type on line " + myLexScanner.getLineNumber());
				System.exit(1);
				break;
		}
	}
	
	//STMT_SEC -> STMT | STMT STMT_SEC
	//The method for STMT_SEC. It will call STMT, and on return from it then it will check the next token
	//End is checked for because it could be after the STMT_SEC in rule 01, or after the IFSTMT in rule 09
	//Else is also checked for because it could be after the STMT_SEC in rule 09, leading into another STMT_SEC
	//If either is detected then return back to where it was called, otherwise recurse and call STMT_SEC again
	private void stmtSec() {
		depth++;
		printDepth("STMT_SEC");
		stmt();

		if (myLexScanner.getNextToken() == theScanner.END) {
			return;
		}
		else if(myLexScanner.getNextToken() == theScanner.ELSE) {
			return;
		}
		else {
			stmtSec();
		}
		depth--;
	}

	//STMT -> ASSIGN | IFSTMT | WHILESTMT | INPUT | OUTPUT
	//The method for STMT. It checks the next token to see which stmt it is, then calls the respective one, and prints an error if it doesn't match
	private void stmt() {
		depth++;
		printDepth("STMT");
		switch(myLexScanner.getNextToken()) {
			case (theScanner.ID):
				assign();
				break;
			case (theScanner.IF):
				ifStmt();
				break;
			case (theScanner.WHILE):
				whileStmt();
				break;
			case (theScanner.INPUT):
				input();
				break;
			case (theScanner.OUTPUT):
				output();
				break;
			default:
				System.out.println("ERROR! Invalid token on line " + myLexScanner.getLineNumber());
				System.exit(1);
				break;
		}
		depth--;
	}

	//ASSIGN -> ID := EXPR ;
	//The method for ASSIGN. It checks for the := operator, and if detected will consume it and call expr, otherwise it errors out
	//Then upon return from expr, it checks for a semicolon and consume it, otherwise it errors out
	private void assign() {
		depth++;
		printDepth("ASSIGN");
		myLexScanner.lex();

		if (myLexScanner.getNextToken() == theScanner.ASSIGNMENT) {
			myLexScanner.lex();
			expr();
		}
		else {
			System.out.println("ERROR! Expected := on line " + myLexScanner.getLineNumber());
			System.exit(1);
		}
		if (myLexScanner.getNextToken() == theScanner.SEMICOLON) {
			myLexScanner.lex();
		}
		else {
			System.out.println("ERROR! Expected ; on line " + myLexScanner.getLineNumber());
			System.exit(1);
		}
		depth--;
	}

	//EXPR -> FACTOR | FACTOR + EXPR | FACTOR - EXPR
	//The method for EXPR. It calls factor, and then on return it checks if the next token is an add or sub operator, then consumes it and recurses
	private void expr() {
		depth++;
		printDepth("EXPR");
		factor();

		if (myLexScanner.getNextToken() == theScanner.ADD_OP || myLexScanner.getNextToken() == theScanner.SUB_OP) {
			myLexScanner.lex();
			expr();
		}
		depth--;
	}

	//FACTOR -> OPERAND | OPERAND * FACTOR | OPERAND / FACTOR
	//The method for FACTOR. It calls operand, and then on return it checks if the next token is a multiply or divide operator, then consumes it and recurses
	private void factor() {
		depth++;
		printDepth("FACTOR");
		operand();

		if (myLexScanner.getNextToken() == theScanner.MULT_OP || myLexScanner.getNextToken() == theScanner.DIV_OP) {
			myLexScanner.lex();
			factor();
		}
		depth--;
	}

	//OPERAND -> NUM | ID | ( EXPR )
	//The method for OPERAND. It checks to see if the operand is an ID, a number, or a left parentheses
	//It checks if the ID is in the symbol table, and if not then errors out as an undeclared identifier
	//If not an ID, it checks if it is a number, and then consumes it. Then it checks if it is a left parentheses
	//It calls expr after the left parentheses, and then verifies the expected right parentheses, or errors out
	//If it was not a num, id, or expr, it is invalid and caught by the default
	private void operand() {
		depth++;
		printDepth("OPERAND");
		switch (myLexScanner.getNextToken()) {
			case (theScanner.ID):
				if (symbolTable.contains(myLexScanner.getLexeme()) == true) {
					myLexScanner.lex();
				}
				else {
					System.out.println("ERROR! Undeclared identifier on line " + myLexScanner.getLineNumber());
					System.exit(1);
				}
				break;
			case (theScanner.NUMBER):
				myLexScanner.lex();
				break;
			case (theScanner.LEFT_PAREN):
				myLexScanner.lex();
				expr();
				if (myLexScanner.getNextToken() == theScanner.RIGHT_PAREN) {
					myLexScanner.lex();
				}
				else {
					System.out.println("ERROR! Expected ) on line " + myLexScanner.getLineNumber());
					System.exit(1);
				}
			default:
				System.out.println("ERROR! Unexpected token on line " + myLexScanner.getLineNumber());
				System.exit(1);
				break;
		}
		depth--;
	}

	//INPUT -> input ID_LIST ;
	//The method for INPUT. It consumes the input token, and then calls id list
	//After the return from id list, it checks for a semicolon. If there is a semicolon, it consumes it and returns
	//If no semicolon then it errors out
	private void input() {
		depth++;
		printDepth("INPUT");
		myLexScanner.lex();
		idList();

		if (myLexScanner.getNextToken() == theScanner.SEMICOLON) {
			myLexScanner.lex();
			return;
		}
		else {
			System.out.println("ERROR! Expected ; on line " + myLexScanner.getLineNumber());
			System.exit(1);
		}
		depth--;
	}

	//OUTPUT -> output ID_LIST | output NUM ;
	//The method for OUTPUT. It consumes the output token, and then checks for an ID or number
	//For an ID it calls id list, and for a number it consumes it. If no ID or number then it errors out
	//After checking for an ID or number, it checks for the semicolon. If there is, then it consumes it, otherwise, error out
	private void output() {
		depth++;
		printDepth("OUTPUT");
		myLexScanner.lex();

		if (myLexScanner.getNextToken() == theScanner.ID) {
			idList();
		}
		else if (myLexScanner.getNextToken() == theScanner.NUMBER) {
			myLexScanner.lex();
		}
		else {
			System.out.println("ERROR! Invalid token on line " + myLexScanner.getLineNumber());
			System.exit(1);
		}

		if (myLexScanner.getNextToken() == theScanner.SEMICOLON) {
			myLexScanner.lex();
		}
		else {
			System.out.println("ERROR! Expected ; on line " + myLexScanner.getLineNumber());
			System.exit(1);
		}
		depth--;
	}

	//IFSTMT -> if COMP then STMT_SEC end if ; | if COMP then STMT_SEC else STMT_SEC end if ;
	//The method for IFSTMT. It consumes the if and calls comp to handle the operands
	//After the return from operands, it checks for then. If no then, then error out, otherwise consume it and call stmt sec
	//After the return from stmt sec, it checks for else. If there is an else, consume it and call stmt sec again
	//Regardless of else or no else, afterwards it checks for end. If no end, then error out, otherwise consume it and check for if
	//After checking for if, then check for the semicolon and consume it, otherwise error out
	private void ifStmt() {
		depth++;
		printDepth("IF_STMT");
		myLexScanner.lex();
		comp();

		if (myLexScanner.getNextToken() == theScanner.THEN) {
			myLexScanner.lex();
			stmtSec();

			if (myLexScanner.getNextToken() == theScanner.ELSE) {
				myLexScanner.lex();
				stmtSec();
			}

			if (myLexScanner.getNextToken() == theScanner.END) {
				myLexScanner.lex();
				if (myLexScanner.getNextToken() == theScanner.IF) {
					myLexScanner.lex();
					if (myLexScanner.getNextToken() == theScanner.SEMICOLON) {
						myLexScanner.lex();
					}
					else {
						System.out.println("ERROR! Expected ; on line " + myLexScanner.getLineNumber());
						System.exit(1);
					}
				}
				else {
					System.out.println("ERROR! Expected if on line " + myLexScanner.getLineNumber());
					System.exit(1);
				}
			}
		}
		else {
			System.out.println("ERROR! Expected then on line " + myLexScanner.getLineNumber());
			System.exit(1);
		}
		depth--;
	}

	//WHILESTMT -> while COMP loop STMT_SEC end loop ;
	//The method for WHILESTMT. It first consumes the while and calls comp to handle the operands
	//After the return from operands, it checks for loop. If no loop then error out, otherwise consume it and call stmt sec
	//After the return from stmt sec, it checks for end. If no end then error out, otherwise consume it and check for a semicolon
	//Consume the semicolon, or error out if it does not exist
	private void whileStmt() {
		depth++;
		printDepth("WHILE_STMT");
		myLexScanner.lex();
		comp();

		if (myLexScanner.getNextToken() == theScanner.LOOP) {
			myLexScanner.lex();
			stmtSec();

			if(myLexScanner.getNextToken() == theScanner.END) {
				myLexScanner.lex();
				if (myLexScanner.getNextToken() == theScanner.LOOP) {
					myLexScanner.lex();
					if(myLexScanner.getNextToken() == theScanner.SEMICOLON) {
						myLexScanner.lex();
					}
					else {
						System.out.println("ERROR! Expected ; on line " + myLexScanner.getLineNumber());
						System.exit(1);
					}
				}
				else {
					System.out.println("ERROR! Expected loop on line " + myLexScanner.getLineNumber());
					System.exit(1);
				}
			}
			else {
				System.out.println("ERROR! Expected end on line " + myLexScanner.getLineNumber());
				System.exit(1);
			}
		}
		else {
			System.out.println("ERROR! Expected loop on line " + myLexScanner.getLineNumber());
			System.exit(1);
		}
		depth--;
	}

	//COMP -> ( OPERAND = OPERAND ) | ( OPERAND <> OPERAND ) | ( OPERAND > OPERAND ) | ( OPERAND < OPERAND )
	//The method for COMP. It checks for the left parentheses and consumes it, otherwise it errors out
	//Then it calls operand. After operand it checks for the next token to be the =, <>, <, or > and consume it then call operand again
	//If it was not one of the operands, it errors out. After the second operand, it checks for the right parentheses
	//If it does not exist, then error out, otherwise consume it
	private void comp() {
		depth++;
		printDepth("COMP");
		
		if (myLexScanner.getNextToken() == theScanner.LEFT_PAREN) {
			myLexScanner.lex();
		}
		else {
			System.out.println("ERROR! Expected ( on line " + myLexScanner.getLineNumber());
			System.exit(1);
		}

		operand();

		switch(myLexScanner.getNextToken()) {
			case (theScanner.EQUALS):
			case (theScanner.NOT_EQUALS):
			case (theScanner.GREATER_THAN):
			case (theScanner.LESS_THAN):
				myLexScanner.lex();
				operand();
				break;
			default:
				System.out.println("ERROR! Unexpected operator on line " + myLexScanner.getLineNumber());
				System.exit(1);
				break;
		}

		if (myLexScanner.getNextToken() == theScanner.RIGHT_PAREN) {
			myLexScanner.lex();
		}
		else {
			System.out.println("ERROR! Expected ) on line " + myLexScanner.getLineNumber());
			System.exit(1);
		}
		depth--;
	}

	//A method for printing the grammar at depth for easier debugging in the terminal and stack tracing
	private void printDepth(String someText) {
		for (int i = 0; i < depth; i++) {
			System.out.print(" ");
		}
		System.out.println(someText);
	}
}
