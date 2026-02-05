import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        InMemoryDB<String> db =
                new InMemoryDB<>();

        CommandParser parser =
                new CommandParser();

        boolean appRunning = true;

        System.out.println(
                "Command Driven In-Memory DB Started");

        while (appRunning) {

            System.out.print("DB > ");

            String input = sc.nextLine();

            try {

                CommandParser.Command cmd =
                        parser.parse(input);

                if (cmd == null) continue;

                switch (cmd.getType()) {

                    case PUT:
                        db.put(
                                cmd.getKey(),
                                cmd.getValue(),
                                cmd.getTtl()
                        );
                        break;

                    case GET:
                        db.get(cmd.getKey());
                        break;

                    case DELETE:
                        db.delete(cmd.getKey());
                        break;

                    case SHOW:
                        db.showAll();
                        break;

                    case STOP:
                        db.stop();
                        break;

                    case START:
                        db.start();
                        break;

                    case EXIT:
                        appRunning = false;
                        System.out.println(
                                "Exiting...");
                        break;
                }

            } catch (Exception e) {
                System.out.println(
                        "Error: " + e.getMessage());
            }
        }

        sc.close();
    }
}
