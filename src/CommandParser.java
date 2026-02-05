public class CommandParser {

    public static class Command {

        public enum Type {
            PUT, GET, DELETE,
            STOP, START, EXIT,
            SHOW
        }

        private final Type type;
        private final Integer key;
        private final String value;
        private final Long ttl;

        public Command(Type type,
                       Integer key,
                       String value,
                       Long ttl) {
            this.type = type;
            this.key = key;
            this.value = value;
            this.ttl = ttl;
        }

        public Type getType() { return type; }
        public Integer getKey() { return key; }
        public String getValue() { return value; }
        public Long getTtl() { return ttl; }
    }

    public Command parse(String input) {

        String[] parts =
                input.trim().split("\\s+");

        if (parts.length == 0) return null;

        String cmd =
                parts[0].toUpperCase();

        try {

            switch (cmd) {

                case "PUT":

                    if (parts.length < 3)
                        throw new RuntimeException(
                                "PUT needs key & value");

                    Integer key =
                            Integer.parseInt(parts[1]);

                    String value = parts[2];
                    Long ttl = null;

                    if (parts.length == 4) {
                        ttl =
                                Long.parseLong(parts[3]);

                        if (ttl <= 0)
                            throw new RuntimeException(
                                    "TTL must > 0");
                    }

                    return new Command(
                            Command.Type.PUT,
                            key, value, ttl
                    );

                case "GET":
                case "DELETE":

                    return new Command(
                            Command.Type.valueOf(cmd),
                            Integer.parseInt(parts[1]),
                            null, null
                    );

                case "STOP":
                case "START":
                case "EXIT":
                case "SHOW":

                    return new Command(
                            Command.Type.valueOf(cmd),
                            null, null, null
                    );

                default:
                    throw new RuntimeException(
                            "Invalid command");
            }

        } catch (NumberFormatException e) {
            throw new RuntimeException(
                    "Key/TTL must be integer");
        }
    }
}
