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
			else {
				//stmtSec();
			}
		}
	}

	public void declSec() {
		System.out.println("DECL_SEC");
		decl();

		if (myLexScanner.getNextToken() != theScanner.BEGIN) {
			declSec();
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
}
