import java.util.Scanner;

public class VocabularyTrainer {
    static Scanner input = new Scanner(System.in);
    // English, romanised Khmer, category
    static String[][] words = {
            {"hello","sousdey","greetings"}, {"thank you","arkoun","greetings"},
            {"goodbye","lea hai","greetings"}, {"sorry","som tos","greetings"},
            {"yes (male speaker)","baat","greetings"}, {"no","ot te","greetings"},
            {"good morning","arun sousdey","greetings"}, {"good night","reatrey sousdey","greetings"},
            {"how are you?","sok sabay te","greetings"}, {"I am fine","sok sabay","greetings"},
            {"please","som","greetings"}, {"welcome","som sva kum","greetings"},
            {"see you again","choub knea mdong tiet","greetings"}, {"good luck","somnang laor","greetings"},
            {"congratulations","ab or sator","greetings"},
            {"water","teuk","food"}, {"rice","bay","food"}, {"fish","trei","food"},
            {"meat","sach","food"}, {"chicken","moan","food"}, {"egg","pong","food"},
            {"milk","teuk dos ko","food"}, {"coffee","kafe","food"}, {"tea","te","food"},
            {"bread","nom pang","food"}, {"banana","chek","food"}, {"mango","svay","food"},
            {"salt","ambel","food"}, {"sugar","skor","food"}, {"vegetables","banlae","food"},
            {"house","pteah","daily life"}, {"school","sala","daily life"},
            {"book","sievphov","daily life"}, {"pen","bich","daily life"},
            {"car","lan","daily life"}, {"money","luy","daily life"},
            {"friend","mitt","daily life"}, {"mother","madai","daily life"},
            {"father","ovpuk","daily life"}, {"chair","kao ei","daily life"},
            {"table","tok","daily life"}, {"door","tvear","daily life"},
            {"road","plov","daily life"}, {"market","phsar","daily life"},
            {"phone","turosap","daily life"}
    };
    static int[] wrong = new int[words.length];
    static String[] names = new String[100];
    static int[] scores = new int[100];
    static int players = 0;

    static int number(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int n = Integer.parseInt(input.nextLine().trim());
                if (n >= min && n <= max) return n;
            } catch (NumberFormatException e) { }
            System.out.println("Enter a number from " + min + " to " + max + ".");
        }
    }
    static int random(int n) { return (int)(Math.random() * n); }
    static boolean eligible(int i, String category) {
        return category.equals("all") || words[i][2].equals(category);
    }
    // Each previous mistake adds one chance of selecting that word.
    static int chooseWord(String category, boolean[] asked) {
        int total = 0;
        for (int i = 0; i < words.length; i++)
            if (!asked[i] && eligible(i, category)) total += 1 + wrong[i];
        int ticket = random(total);
        for (int i = 0; i < words.length; i++) {
            if (!asked[i] && eligible(i, category)) {
                ticket -= 1 + wrong[i];
                if (ticket < 0) return i;
            }
        }
        return 0;
    }