import java.lang.reflect.Array;
import java.util.ArrayList;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        //TIP Press <shortcut actionId="ShowIntentionActions"/> with your caret at the highlighted text
        // to see how IntelliJ IDEA suggests fixing it.
        System.out.printf("Hello and welcome!");

        for (int i = 1; i <= 5; i++) {
            //TIP Press <shortcut actionId="Debug"/> to start debugging your code. We have set one <icon src="AllIcons.Debugger.Db_set_breakpoint"/> breakpoint
            // for you, but you can always add more by pressing <shortcut actionId="ToggleLineBreakpoint"/>.
            System.out.println("i = " + i);
        }

//  Palindrome
        int count =0;
        String test = "SIVAVIS";
        int length = test.length();
        for(int i=1 ; i<=length; i++){
            if(test.charAt(i-1)==test.charAt(length-i)){
                count++;
            }
        }
        if(length!=count){
            System.out.println("Not Palindrome");
        }
        else{
            System.out.println("Is a Palindrome");
        }


//        String Reversal
        char[] data = {'a', 'b', 'c'};
        String str = new String(data);
        str.toCharArray();



    }
}