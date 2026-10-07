public class theParser {
	private theScanner myLexScanner;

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

	public void declSec() {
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

	public void decl() {
		System.out.println("DECL");
		idList();

		if (myLexScanner.getNextToken() == theScanner.COLON) {
			myLexScanner.lex();
		}
		type();

		if (myLexScanner.getNextToken() == theScanner.SEMICOLON) {
			myLexScanner.lex();
		}
	}

	public void idList() {
		System.out.println("ID_LIST");
		id();

		if(myLexScanner.getNextToken() == theScanner.COMMA) {
			myLexScanner.lex();
			idList();
		}
	}

	public void id() {
		//figure out the id and if reserved, add to table, etc
		myLexScanner.lex();
	}

	public void type() {
		//figure out int float double
		myLexScanner.lex();
	}
	
	public void stmtSec() {
		System.out.println("STMT_SEC");
		stmt();
		System.out.println(myLexScanner.getNextToken());
		if (myLexScanner.getNextToken() == theScanner.END) {
			return;
		}
		else {
			stmtSec();
		}
	}

	public void stmt() {
		System.out.println("STMT");
		switch(myLexScanner.getNextToken()) {
			case (theScanner.ID):
				assign();
				break;
			case (theScanner.IF):
				//code
				break;
			case (theScanner.WHILE):
				//code
				break;
			case (theScanner.INPUT):
				input();
				break;
			case (theScanner.OUTPUT):
				output();
				break;
			default:
				//code
				break;
		}
	}

	public void assign() {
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

	public void expr() {
		System.out.println("EXPR");
		factor();

		if (myLexScanner.getNextToken() == theScanner.ADD_OP || myLexScanner.getNextToken() == theScanner.SUB_OP) {
			myLexScanner.lex();
			expr();
		}
	}

	public void factor() {
		System.out.println("FACTOR");
		operand();
	}

	public void operand() {
		System.out.println("OPERAND");
		//check for num or id or expr
		myLexScanner.lex();
	}

	public void input() {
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

	public void output() {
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
}
