import java.util.HashSet;

public class theParser {
	private theScanner myLexScanner;
	private HashSet<String> symbolTable = new HashSet<>();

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
			System.out.println("PROGRAM");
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
		System.out.println("DECL_SEC");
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
	}

	private void decl() {
		System.out.println("DECL");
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
		System.out.println("ID_LIST");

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
	}

	private void idList() {
		String lexemeCheck = myLexScanner.getLexeme();
		System.out.println("ID_LIST");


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
	}

	private void id() {
		myLexScanner.lex();
	}

	private void type() {
		//finish
		switch (myLexScanner.getNextToken()) {
			case (theScanner.INT):
				//code
				break;
			case (theScanner.FLOAT):
				//code
				break;
			case (theScanner.DOUBLE):
				//code
				break;
			default:
				break;
		}
		myLexScanner.lex();
	}
	
	private void stmtSec() {
		System.out.println("STMT_SEC");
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
	}

	private void stmt() {
		System.out.println("STMT");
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
	}

	private void assign() {
		System.out.println("ASSIGN");
		myLexScanner.lex();

		if (myLexScanner.getNextToken() == theScanner.ASSIGNMENT) {
			myLexScanner.lex();
			expr();
		}
		if (myLexScanner.getNextToken() == theScanner.SEMICOLON) {
			myLexScanner.lex();
		}
		else {
			System.exit(1);
		}
	}

	private void expr() {
		System.out.println("EXPR");
		factor();

		if (myLexScanner.getNextToken() == theScanner.ADD_OP || myLexScanner.getNextToken() == theScanner.SUB_OP) {
			myLexScanner.lex();
			expr();
		}
	}

	private void factor() {
		System.out.println("FACTOR");
		operand();

		if (myLexScanner.getNextToken() == theScanner.MULT_OP || myLexScanner.getNextToken() == theScanner.DIV_OP) {
			myLexScanner.lex();
			factor();
		}
	}

	private void operand() {
		System.out.println("OPERAND");
		//check for num or id or expr
		myLexScanner.lex();
	}

	private void input() {
		System.out.println("INPUT");
		myLexScanner.lex();
		idList();

		if (myLexScanner.getNextToken() == theScanner.SEMICOLON) {
			myLexScanner.lex();
			return;
		}
		else {
			System.exit(1);
		}
	}

	private void output() {
		System.out.println("OUTPUT");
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
	}

	private void ifStmt() {
		System.out.println("IF_STMT");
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
	}

	private void whileStmt() {
		System.out.println("WHILE");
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
	}

	private void comp() {
		System.out.println("COMP");
		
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
	}
}
