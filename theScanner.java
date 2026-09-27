import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;


public class theScanner {
    int character;
    char theChar;
    BufferedReader reader;

    public theScanner(String fileName) throws IOException {
        reader = new BufferedReader(new FileReader(fileName));
    }

    public void getChar(String fileName) {

    }

    
}
/* try (BufferedReader readerr = new BufferedReader(new FileReader("inputtest2.txt"))) {

        int character;
        
        while ((character = reader.read()) != -1) {
            char ch = (char) character;
            System.out.print(ch);
        }
    } catch (IOException e) {
        e.printStackTrace();
    } */