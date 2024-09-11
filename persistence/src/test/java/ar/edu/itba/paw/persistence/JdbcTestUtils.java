package ar.edu.itba.paw.persistence;

import java.sql.Timestamp;
import java.util.List;

import ar.edu.itba.paw.models.*;
import org.springframework.jdbc.core.JdbcTemplate;

public class JdbcTestUtils {
    public static int countRowsInTableWhere(JdbcTemplate jdbcTemplate, String table, String where) {
        Integer count = jdbcTemplate.queryForObject(String.format("SELECT COUNT(*) FROM %s WHERE %s", table, where),
                Integer.class);
        return count != null ? count : 0;
    }

    public static int countRowsInTable(JdbcTemplate jdbcTemplate, String table) {
        Integer count = jdbcTemplate.queryForObject(String.format("SELECT COUNT(*) FROM %s", table), Integer.class);
        return count != null ? count : 0;
    }

    public static void deleteFromTables(JdbcTemplate jdbcTemplate, String... tables) {
        for (String table : tables) {
            jdbcTemplate.execute(String.format("DELETE FROM %s", table));
        }
    }

    public class Preexisting {
        private static final Timestamp EPOCH_GMT_M3 = new Timestamp(10_800_000);

        public static void setup() {
            JdbcTestUtils.Preexisting.Users.HUMAN.setRoles(List.of(Roles.USER, Roles.ADMIN));
            JdbcTestUtils.Preexisting.Users.BOT.setRoles(List.of(Roles.USER));

            JdbcTestUtils.Preexisting.Threads.SIMPLE.setTags(List.of());
            JdbcTestUtils.Preexisting.Threads.SIMPLE.setAttachments(List.of());

            JdbcTestUtils.Preexisting.Threads.NO_CORRECT.setTags(List.of(JdbcTestUtils.Preexisting.Tags.TAG));
            JdbcTestUtils.Preexisting.Threads.NO_CORRECT.setAttachments(List.of());

            JdbcTestUtils.Preexisting.Threads.FULL
                    .setTags(List.of(JdbcTestUtils.Preexisting.Tags.TAG, JdbcTestUtils.Preexisting.Tags.TAG2));
            JdbcTestUtils.Preexisting.Threads.FULL
                    .setAttachments(List.of(JdbcTestUtils.Preexisting.Images.USED.getId()));

            JdbcTestUtils.Preexisting.Answers.OFFTOPIC.setAttachments(List.of());
            JdbcTestUtils.Preexisting.Answers.WRONG.setAttachments(List.of());
            JdbcTestUtils.Preexisting.Answers.RIGHT
                    .setAttachments(List.of(JdbcTestUtils.Preexisting.Images.USED.getId()));
        }

        public class Images {
            public static final Image USED = new Image(1, "I".getBytes());
            public static final Image UNUSED = new Image(2, "H".getBytes());
        }

        public class Tags {
            public static final Tag TAG = new Tag(1, "tag1");
            public static final Tag TAG2 = new Tag(2, "tag2");
        }

        public class Users {
            public static final User HUMAN = new User(1, "user@itba.edu.ar");
            public static final User BOT = new User(2, "bot@itba.edu.ar");
            public static final User BOTTI = new User(3, "botti@itba.edu.ar");
            public static final String PASSWORD = "123";
        }

        public class EmailValidations {
            public static final EmailValidation EV1 = new EmailValidation(1,"abcdefghijk", EPOCH_GMT_M3);
            public static final EmailValidation EV2 = new EmailValidation(2,"abcdefg", EPOCH_GMT_M3);
            public static final EmailValidation EV3 = new EmailValidation(3,"testToken", EPOCH_GMT_M3);
        }

        public class Threads {
            private static final long HUMAN_ID = Preexisting.Users.HUMAN.getId();
            private static final String HUMAN_EMAIL = Preexisting.Users.HUMAN.getEmail();

            public static final UserThread SIMPLE = new UserThread(1, new UserWithoutRoles(HUMAN_ID, HUMAN_EMAIL), "No answer", "Body", EPOCH_GMT_M3,
                    null);

            public static final UserThread NO_CORRECT = new UserThread(2, new UserWithoutRoles(HUMAN_ID, HUMAN_EMAIL), "1 answer", "Body",
                    EPOCH_GMT_M3, null);

            public static final UserThread FULL = new UserThread(3, new UserWithoutRoles(HUMAN_ID, HUMAN_EMAIL), "2 answers and 1 correct",
                    "Body with images and tags", new Timestamp(EPOCH_GMT_M3.getTime() + 1000), 3L);
        }

        public class Answers {
            private static final long BOT_ID = Preexisting.Users.BOT.getId();
            private static final long HUMAN_ID = Preexisting.Users.HUMAN.getId();
            private static final String HUMAN_EMAIL = Preexisting.Users.HUMAN.getEmail();
            private static final String BOT_EMAIL = Preexisting.Users.BOT.getEmail();
            private static final long NO_CORRECT_ID = Preexisting.Threads.FULL.getId();
            private static final long FULL_ID = Preexisting.Threads.FULL.getId();

            public static final UserAnswer OFFTOPIC = new UserAnswer(1, new UserWithoutRoles(BOT_ID, BOT_EMAIL), NO_CORRECT_ID,
                    "Off topic", EPOCH_GMT_M3);

            public static final UserAnswer WRONG = new UserAnswer(2, new UserWithoutRoles(BOT_ID, BOT_EMAIL), FULL_ID, "Wrong",
                    EPOCH_GMT_M3);

            public static final UserAnswer RIGHT = new UserAnswer(3, new UserWithoutRoles(HUMAN_ID, HUMAN_EMAIL), FULL_ID,
                    "Correct and with images", EPOCH_GMT_M3);
        }
    }
}
