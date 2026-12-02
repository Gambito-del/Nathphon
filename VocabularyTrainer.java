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
    static boolean multipleChoice(int correct) {
        int[] options = new int[4];
        int position = random(4);
        for (int i = 0; i < 4; i++) options[i] = -1;
        options[position] = correct;
        for (int i = 0; i < 4; i++) {
            if (i == position) continue;
            int candidate;
            boolean duplicate;
            do {
                candidate = random(words.length);
                duplicate = false;
                for (int j = 0; j < 4; j++)
                    if (options[j] == candidate) duplicate = true;
            } while (duplicate);
            options[i] = candidate;
        }
        for (int i = 0; i < 4; i++)
            System.out.println((i + 1) + ". " + words[options[i]][1]);
        return number("Answer: ", 1, 4) - 1 == position;
    }
    // Allow one inserted, deleted or replaced letter, or one swapped pair.
    static boolean closeAnswer(String a, String b) {
        a = a.toLowerCase(java.util.Locale.ROOT);
        b = b.toLowerCase(java.util.Locale.ROOT);
        if (b.length() < 3 || a.isEmpty() || Math.abs(a.length()-b.length()) > 1) return false;
        // Do not give partial credit for a different known vocabulary answer.
        for (String[] entry : words)
            if (a.equalsIgnoreCase(entry[1]) && !a.equals(b)) return false;
        if (a.length() == b.length()) {
            int first = -1, second = -1, differences = 0;
            for (int i = 0; i < a.length(); i++) {
                if (a.charAt(i) != b.charAt(i)) {
                    differences++;
                    if (differences == 1) first = i;
                    if (differences == 2) second = i;
                }
            }
            return differences == 1 || (differences == 2 && second == first+1
                    && a.charAt(first) == b.charAt(second) && a.charAt(second) == b.charAt(first));
        }
        String longer = a.length() > b.length() ? a : b;
        String shorter = a.length() > b.length() ? b : a;
        for (int i = 0; i < longer.length(); i++)
            if ((longer.substring(0,i) + longer.substring(i+1)).equals(shorter)) return true;
        return false;
    }
    static String compact(String s) {
        return s.replaceAll("\\s+", "").toLowerCase(java.util.Locale.ROOT);
    }
    static boolean missingSpace(String answer, String expected) {
        return answer.chars().filter(c -> c == ' ').count()
                < expected.chars().filter(c -> c == ' ').count();
    }
    static int typingPoints(String answer, String expected) {
        if (answer.equalsIgnoreCase(expected)) return 10;
        String a = compact(answer), b = compact(expected);
        for (String[] entry : words)
            if (a.equals(compact(entry[1])) && !a.equals(b)) return 0;
        if (a.equals(b)) return 5;
        if (missingSpace(answer, expected)) return closeAnswer(a, b) ? 3 : 0;
        return closeAnswer(answer, expected) ? 5 : 0;
    }
    static void revise(int[] missed, String category) {
        boolean[] used = new boolean[words.length];
        System.out.println("\nRevise these five words (missed words first):");
        for (int k = 0; k < 5; k++) {
            int best = -1;
            for (int i = 0; i < words.length; i++)
                if (!used[i] && eligible(i, category) && (best == -1 || missed[i] > missed[best])) best = i;
            if (best == -1) break;
            used[best] = true;
            System.out.println(words[best][0] + " = " + words[best][1] + " (missed " + missed[best] + ")");
        }
    }
    static void leaderboard() {
        // Sort scores descending, moving the matching names too.
        for (int i = 0; i < players - 1; i++) {
            for (int j = 0; j < players - 1 - i; j++) {
                if (scores[j] < scores[j+1]) {
                    int s = scores[j]; scores[j] = scores[j+1]; scores[j+1] = s;
                    String n = names[j]; names[j] = names[j+1]; names[j+1] = n;
                }
            }
        }
        System.out.println("\n--- LEADERBOARD (this run) ---");
        for (int i = 0; i < players; i++) System.out.println((i+1) + ". " + names[i] + ": " + scores[i]);
    }
    static void play() {
        System.out.print("Your name: ");
        String name = input.nextLine().trim();
        if (name.isEmpty()) name = "Player";
        int mode = number("1. Multiple choice  2. Typing: ", 1, 2);
        String[] categories = {"all", "greetings", "food", "daily life"};
        String category = categories[number("1. All  2. Greetings  3. Food  4. Daily life: ", 1, 4)-1];
        int maxQuestions = 0;
        for (int i = 0; i < words.length; i++)
            if (eligible(i, category)) maxQuestions++;
        int count = number("Number of questions (1-" + maxQuestions + "): ", 1, maxQuestions);
        boolean[] asked = new boolean[words.length];
        int hearts = 3, streak = 0, score = 0, correct = 0, partial = 0, partialPoints = 0, attempted = 0;
        int[] missed = new int[words.length];
        while (attempted < count && hearts > 0) {
            int word = chooseWord(category, asked);
            asked[word] = true;
            attempted++;
            System.out.println("\nQuestion " + attempted + "/" + count + " | Hearts: " + hearts + " | Streak: " + streak + " | Score: " + score);
            System.out.println("Translate to Khmer: " + words[word][0]);
            boolean right;
            int credit = 0;
            boolean spacing = false;
            if (mode == 1) right = multipleChoice(word);
            else {
                System.out.print("Answer: ");
                String answer = input.nextLine().trim();
                credit = typingPoints(answer, words[word][1]);
                right = credit == 10;
                spacing = missingSpace(answer, words[word][1]) || (compact(answer).equals(compact(words[word][1])) && !right);
            }
            if (right) {
                correct++; streak++; score += 10;
                System.out.println("Correct! +10 points");
                if (streak % 3 == 0) { score += 5; System.out.println("Streak bonus! +5 points"); }
            } else if (credit > 0) {
                partial++; partialPoints += credit; score += credit; wrong[word]++; missed[word]++;
                System.out.println("Streak protected! Your streak remains at " + streak + ".");
                System.out.println("Almost correct! +" + credit + " points. Answer: " + words[word][1]);
                if (spacing) System.out.println("Remember to use spaces as shown: they separate words in romanised Khmer and make phrases easier to read.");
            } else {
                hearts--; streak = 0; wrong[word]++; missed[word]++;
                System.out.println("Incorrect. Answer: " + words[word][1]);
            }
        }
        if (hearts == 0) {
            System.out.println("Game over!");
            if (mode == 2) {
                System.out.println("You have lost all three lives, but every mistake is a chance to learn. Keep practising and try again!");
            }
        }
        System.out.println("\nFinal score: " + score + " points");
        System.out.printf("Accuracy: %.1f%% (%d correct, %d almost correct, %d attempted)%n", 100.0 * (correct + partialPoints / 10.0) / attempted, correct, partial, attempted);
        revise(missed, category);
        if (players < names.length) { names[players] = name; scores[players] = score; players++; }
        leaderboard();
    }
    public static void main(String[] args) {
        System.out.println("=== KHMER-ENGLISH VOCABULARY TRAINER ===");
        do { play(); } while (players < names.length && number("\n1. Play again  2. Exit: ", 1, 2) == 1);
        System.out.println("Thanks for playing!");
    }
}
