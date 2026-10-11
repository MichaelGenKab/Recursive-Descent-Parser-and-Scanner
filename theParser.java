import java.util.HashSet;

public class theParser {
	private theScanner myLexScanner;
	private HashSet<String> symbolTable = new HashSet<>();
	private int depth;

	public theParser(theScanner scanner) {
		myLexScanner = scanner;
	}
    
	public void program() {
		myLexScanner.lex();
		
		if (myLexScanner.getNextToken() != theScanner.PROGRAM) {
			System.out.println("Not program!");
			System.exit(1);
		}
		else {
			printDepth("PROGRAM");
			myLexScanner.lex();

			if (myLexScanner.getNextToken() != theScanner.BEGIN) {
				declSec();
			}

			myLexScanner.lex();
			stmtSec();
		}
		
		if (myLexScanner.getNextToken() == theScanner.END) {
			myLexScanner.lex();
			if (myLexScanner.getNextToken() == theScanner.SEMICOLON) {
				myLexScanner.lex();
			}
			else {
				System.exit(1);
			}
		}
		else {
			System.exit(1);
		}
	}

	private void declSec() {
		depth++;
		printDepth("DECL_SEC");
		decl();

		if (myLexScanner.getNextToken() == theScanner.ID) {
			declSec();
		}
		else if (myLexScanner.getNextToken() == theScanner.BEGIN) {
			return;
		}
		else {
			System.exit(1);
		}
		depth--;
	}

	private void decl() {
		depth++;
		printDepth("DECL");
		declIdList();

		if (myLexScanner.getNextToken() == theScanner.COLON) {
			myLexScanner.lex();
		}
		else {
			//error, expected :
			System.exit(1);
		}
		type();

		if (myLexScanner.getNextToken() == theScanner.SEMICOLON) {
			myLexScanner.lex();
		}
		else {
			//error, expected ;
			System.exit(1);
		}
	}

	private void declIdList() {
		String lexemeCheck = myLexScanner.getLexeme();
		depth++;
		printDepth("ID_LIST");

		if (myLexScanner.getNextToken() != theScanner.ID) {
			if(myLexScanner.isReserved(lexemeCheck) == true) {
				//print is a reserved keyword, not allowed in declId
				System.exit(1);
			}
			//print not first id error ex ,y:int;
			System.exit(1);
		}
		
		if (symbolTable.contains(lexemeCheck) == true) {
			//print existing symbol error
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

	private void idList() {
		String lexemeCheck = myLexScanner.getLexeme();
		depth++;
		printDepth("ID_LIST");


		if (myLexScanner.getNextToken() != theScanner.ID) {
			if(myLexScanner.isReserved(lexemeCheck) == true) {
				//print is a reserved keyword, not allowed in id
				System.exit(1);
			}
			//print not first id error ex ,y:int;
			System.exit(1);
		}
		
		if (symbolTable.contains(lexemeCheck) == false) {
			//print nonexisting symbol error
			System.exit(1);
		}

		id();

		if (myLexScanner.getNextToken() == theScanner.COMMA) {
			myLexScanner.lex();
			idList();
		}
		depth--;
	}

	private void id() {
		myLexScanner.lex();
	}

	private void type() {
		switch (myLexScanner.getNextToken()) {
			case (theScanner.INT):
			case (theScanner.FLOAT):
			case (theScanner.DOUBLE):
				myLexScanner.lex();
				break;
			default:
				//Print not a correct type message
				System.exit(1);
				break;
		}
	}
	
	private void stmtSec() {
		depth++;
		printDepth("STMT_SEC");
		stmt();
		//System.out.println(myLexScanner.getNextToken());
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
				System.exit(1);
				break;
		}
		depth--;
	}

	private void assign() {
		depth++;
		printDepth("ASSIGN");
		myLexScanner.lex();

		if (myLexScanner.getNextToken() == theScanner.ASSIGNMENT) {
			myLexScanner.lex();
			expr();
		}
		else {
			//print expected a := operator
			System.exit(1);
		}
		if (myLexScanner.getNextToken() == theScanner.SEMICOLON) {
			myLexScanner.lex();
		}
		else {
			System.exit(1);
		}
		depth--;
	}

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

	private void operand() {
		depth++;
		printDepth("OPERAND");
		switch (myLexScanner.getNextToken()) {
			case (theScanner.ID):
				if (symbolTable.contains(myLexScanner.getLexeme()) == true) {
					myLexScanner.lex();
				}
				else {
					//Undeclared ID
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
					//print expected ) error for ( expr )
					System.exit(1);
				}
			default:
				//print not an operand
				System.exit(1);
				break;
		}
		depth--;
	}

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
			System.exit(1);
		}
		depth--;
	}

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
			System.exit(1);
		}

		if (myLexScanner.getNextToken() == theScanner.SEMICOLON) {
			myLexScanner.lex();
		}
		else {
			System.exit(1);
		}
		depth--;
	}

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
						System.exit(1);
					}
				}
				else {
					System.exit(1);
				}
			}
		}
		else {
			System.exit(1);
		}
		depth--;
	}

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
						System.exit(1);
					}
				}
				else {
					System.exit(1);
				}
			}
			else {
				System.exit(1);
			}
		}
		else {
			System.exit(1);
		}
		depth--;
	}

	private void comp() {
		depth++;
		printDepth("COMP");
		
		if (myLexScanner.getNextToken() == theScanner.LEFT_PAREN) {
			myLexScanner.lex();
		}
		else {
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
				System.exit(1);
				break;
		}

		if (myLexScanner.getNextToken() == theScanner.RIGHT_PAREN) {
			myLexScanner.lex();
		}

		else {
			System.exit(1);
		}
		depth--;
	}

	private void printDepth(String someText) {
		for (int i = 0; i < depth; i++) {
			System.out.print(" ");
		}
		System.out.println(someText);
	}
}
