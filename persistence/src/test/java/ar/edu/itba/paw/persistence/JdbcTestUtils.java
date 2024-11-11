package ar.edu.itba.paw.persistence;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.persistence.EntityManager;

import ar.edu.itba.paw.models.*;

public class JdbcTestUtils {
    public static int countRowsInTableWhere(EntityManager em, String table, String where) {
        return ((Number) em
                .createNativeQuery(String.format("SELECT COUNT(*) FROM (SELECT * FROM %s WHERE %s)", table, where))
                .getSingleResult())
                .intValue();
    }

    public static int countRowsInTable(EntityManager em, String table) {
        return ((Number) em
                .createNativeQuery(String.format("SELECT COUNT(*) FROM (SELECT * FROM %s)", table))
                .getSingleResult())
                .intValue();
    }

    public class Preexisting {
        private static final Date EPOCH_GMT_M3 = new Date(10_800_000);

        private static <T> void setWithReflection(Class<T> c, T o, String variable, Object data) {
            try {
                Field f = c.getDeclaredField(variable);
                f.setAccessible(true);
                f.set(o, data);
                f.setAccessible(false);
            } catch (IllegalAccessException | NoSuchFieldException e) {
                throw IllegalAccessError.class.cast(e);
            }
        }

        public static void setup() {
            Images.setup();
            Tags.setup();
            Users.setup();
            EmailValidations.setup();
            Threads.setup();
            Answers.setup();
            Reports.setup();
        }

        public class Images {
            public static final Image USED = new Image("I".getBytes());
            public static final Image UNUSED = new Image("H".getBytes());

            private static void setup() {
                setWithReflection(Image.class, USED, "id", 1L);
                setWithReflection(Image.class, UNUSED, "id", 2L);
            }
        }

        public class Tags {
            public static Tag TAG = new Tag("tag1");
            public static Tag TAG2 = new Tag("tag2");

            private static void setup() {
                setWithReflection(Tag.class, TAG, "id", 1L);
                setWithReflection(Tag.class, TAG2, "id", 2L);
            }
        }

        public class Users {
            private static final Image IMAGE = Preexisting.Images.USED;

            public static final String PASSWORD = "123";

            private static final List<Roles> HUMAN_ROLES = List.of(Roles.Type.USER.get(), Roles.Type.ADMIN.get());
            private static final List<Roles> BOT_ROLES = List.of(Roles.Type.BLOCKED.get());
            private static final List<Roles> BOTTI_ROLES = List.of();

            public static final User HUMAN = new User("user@itba.edu.ar", PASSWORD, new HashSet<>(HUMAN_ROLES));
            public static User BOT = new User("bot@itba.edu.ar", PASSWORD, new HashSet<>(BOT_ROLES));
            public static User BOTTI = new User("botti@itba.edu.ar", PASSWORD, new HashSet<>(BOTTI_ROLES));

            /**
             * @implNote Doesn't configure the variable `upvoted`
             * @implNote Resets the user's roles on invocation
             */
            private static void setup() {
                setWithReflection(User.class, HUMAN, "id", 1L);
                setWithReflection(User.class, HUMAN, "roles", new HashSet<>(HUMAN_ROLES));
                HUMAN.setLanguage(Languages.Type.ES.get());
                HUMAN.setProfilePicture(IMAGE);

                setWithReflection(User.class, BOT, "id", 2L);
                setWithReflection(User.class, BOT, "roles", new HashSet<>(BOT_ROLES));
                BOT.setLanguage(Languages.Type.ES.get());

                setWithReflection(User.class, BOTTI, "id", 3L);
                setWithReflection(User.class, BOTTI, "roles", new HashSet<>(BOTTI_ROLES));
                BOTTI.setLanguage(Languages.Type.ES.get());
            }
        }

        public class EmailValidations {
            private static final User HUMAN = Preexisting.Users.HUMAN;
            private static final User BOT = Preexisting.Users.BOT;
            private static final User BOTTI = Preexisting.Users.BOTTI;

            public static final EmailValidation EV1 = new EmailValidation(HUMAN, "abcdefghijk");
            public static final EmailValidation EV2 = new EmailValidation(BOT, "abcdefg");
            public static final EmailValidation EV3 = new EmailValidation(BOTTI, "testToken");

            private static void setup() {
                setWithReflection(EmailValidation.class, EV1, "userId", 1L);
                setWithReflection(EmailValidation.class, EV1, "createdAt", EPOCH_GMT_M3);

                setWithReflection(EmailValidation.class, EV2, "userId", 2L);
                setWithReflection(EmailValidation.class, EV2, "createdAt", EPOCH_GMT_M3);

                setWithReflection(EmailValidation.class, EV3, "userId", 3L);
                setWithReflection(EmailValidation.class, EV3, "createdAt", EPOCH_GMT_M3);
            }
        }

        public class Communities {
            private static final User HUMAN = Preexisting.Users.HUMAN;
            private static final Image IMAGE = Preexisting.Images.USED;
            private static final Set<Tag> TAGS = Set.of(Preexisting.Tags.TAG, Preexisting.Tags.TAG2);

            public static final Community HELLDIVERS = new Community(1L, HUMAN, IMAGE, "Helldivers", TAGS,
                    "For the republic!", EPOCH_GMT_M3, false, 1, 0, 1);
            public static final Community TERMINIDS = new Community(2L, HUMAN, IMAGE, "Terminids", TAGS, "Bzzzzzzt!",
                    EPOCH_GMT_M3, false, 0, 1, 0);
            public static final Community AUTOMATONS = new Community(3L, HUMAN, IMAGE, "Automatons", TAGS,
                    "Meep Morp Zirp Robot!", EPOCH_GMT_M3, true, 0, 0, 1);
        }

        public class Articles {
            private static final User HUMAN = Preexisting.Users.HUMAN;
            private static final User BOTTI = Preexisting.Users.BOTTI;
            private static final Image IMAGE = Preexisting.Images.USED;
            private static final Set<Tag> TAGS = Set.of(Preexisting.Tags.TAG, Preexisting.Tags.TAG2);

            public static final UserArticle REPUBLIC_MANIFEST = new UserArticle(1L, HUMAN, "Republic manifest",
                    "Friendly fire will be tolerated!", Set.of(IMAGE), TAGS, Communities.HELLDIVERS, EPOCH_GMT_M3,
                    false);
            public static final UserArticle AUTOMATON_WARFARE = new UserArticle(2L, BOTTI, "Automaton Warfare",
                    "Nova-Prime will be taken back", Set.of(IMAGE), TAGS, Communities.AUTOMATONS, EPOCH_GMT_M3, false);
            public static final UserArticle BOTTI_WARFARE = new UserArticle(3L, BOTTI, "BOTTI domination",
                    "And BOTTI will rule the world", Set.of(), TAGS, Communities.AUTOMATONS, EPOCH_GMT_M3, true);
        }

        public class Threads {
            private static final User HUMAN = Preexisting.Users.HUMAN;
            private static final User BOT = Preexisting.Users.BOT;
            private static final Community COMMUNITY = Preexisting.Communities.TERMINIDS;

            public static final UserThread SIMPLE = new UserThread(HUMAN, "No answer", "Body", Set.of(), Set.of(),
                    null);

            public static final UserThread NO_CORRECT = new UserThread(HUMAN, "1 answer", "Body", Set.of(),
                    Set.of(JdbcTestUtils.Preexisting.Tags.TAG), null);

            public static final UserThread FULL = new UserThread(HUMAN, "2 answers and 1 correct",
                    "Body with images and tags", Set.of(JdbcTestUtils.Preexisting.Images.USED),
                    Set.of(JdbcTestUtils.Preexisting.Tags.TAG, JdbcTestUtils.Preexisting.Tags.TAG2), COMMUNITY);

            public static final UserThread SPAM = new UserThread(BOT, "1 answer = 1 pushup",
                    "Please help me do my homework", Set.of(), Set.of(), null);

            private static void setup() {
                setWithReflection(UserThread.class, SIMPLE, "id", 1L);
                setWithReflection(UserContent.class, SIMPLE, "createdAt", EPOCH_GMT_M3);
                setWithReflection(UserThread.class, SIMPLE, "answerCount", 0L);

                setWithReflection(UserThread.class, NO_CORRECT, "id", 2L);
                setWithReflection(UserContent.class, NO_CORRECT, "createdAt", EPOCH_GMT_M3);
                setWithReflection(UserThread.class, NO_CORRECT, "answerCount", 1L);

                setWithReflection(UserThread.class, FULL, "id", 3L);
                setWithReflection(UserContent.class, FULL, "createdAt", new Date(EPOCH_GMT_M3.getTime() + 1000));
                setWithReflection(UserThread.class, FULL, "answerCount", 2L);
                setWithReflection(UserThread.class, FULL, "correct", Preexisting.Answers.RIGHT);

                setWithReflection(UserThread.class, SPAM, "id", 4L);
                setWithReflection(UserContent.class, SPAM, "createdAt", new Date(EPOCH_GMT_M3.getTime() + 1000));
                setWithReflection(UserThread.class, SPAM, "answerCount", 0L);
                setWithReflection(UserContent.class, SPAM, "isHidden", true);
            }
        }

        public class Answers {
            private static final User HUMAN = Preexisting.Users.HUMAN;
            private static final User BOT = Preexisting.Users.BOT;
            private static final User BOTTI = Preexisting.Users.BOTTI;

            private static final UserThread NO_CORRECT = Preexisting.Threads.NO_CORRECT;
            private static final UserThread FULL = Preexisting.Threads.FULL;

            private static final Image IMAGE = Preexisting.Images.USED;

            public static final UserAnswer OFFTOPIC = new UserAnswer(BOT, NO_CORRECT, "Off topic", Set.of());

            public static final UserAnswer WRONG = new UserAnswer(BOT, FULL, "Wrong", Set.of());

            public static final UserAnswer RIGHT = new UserAnswer(HUMAN, FULL, "Correct and with images",
                    Set.of(IMAGE));

            public static final UserAnswer INCEPTION = new UserAnswer(BOT, RIGHT, "Yay!", Set.of());

            private static void setup() {
                setWithReflection(UserAnswer.class, OFFTOPIC, "id", 1L);
                setWithReflection(UserContent.class, OFFTOPIC, "createdAt", EPOCH_GMT_M3);
                setWithReflection(UserAnswer.class, OFFTOPIC, "votesCount", 1L);
                setWithReflection(UserAnswer.class, OFFTOPIC, "upvotes", new HashSet<>(List.of(BOTTI)));
                setWithReflection(UserContent.class, OFFTOPIC, "isHidden", true);

                setWithReflection(UserAnswer.class, WRONG, "id", 2L);
                setWithReflection(UserContent.class, WRONG, "createdAt", EPOCH_GMT_M3);
                setWithReflection(UserAnswer.class, WRONG, "votesCount", 1L);
                setWithReflection(UserAnswer.class, WRONG, "upvotes", new HashSet<>(List.of(BOTTI)));

                setWithReflection(UserAnswer.class, RIGHT, "id", 3L);
                setWithReflection(UserContent.class, RIGHT, "createdAt", new Date(EPOCH_GMT_M3.getTime() + 1000));
                setWithReflection(UserAnswer.class, RIGHT, "votesCount", 3L);
                setWithReflection(UserAnswer.class, RIGHT, "upvotes", new HashSet<>(List.of(HUMAN, BOT, BOTTI)));
                setWithReflection(UserAnswer.class, RIGHT, "replies", new HashSet<>(List.of(INCEPTION)));

                setWithReflection(UserAnswer.class, INCEPTION, "id", 4L);
                setWithReflection(UserContent.class, INCEPTION, "createdAt", new Date(EPOCH_GMT_M3.getTime() + 2000));
                setWithReflection(UserAnswer.class, INCEPTION, "parent", RIGHT);
            }
        }

        public class Reports {
            private static void setup() {
                Threads.setup();
                Answers.setup();
            }

            public class Threads {
                private static final User HUMAN = Preexisting.Users.HUMAN;
                private static final User BOTTI = Preexisting.Users.BOTTI;

                private static final UserThread SIMPLE = Preexisting.Threads.SIMPLE;
                private static final UserThread NO_CORRECT = Preexisting.Threads.NO_CORRECT;
                private static final UserThread FULL = Preexisting.Threads.FULL;
                private static final UserThread SPAM = Preexisting.Threads.SPAM;

                public static final UserThreadReport TESTING = new UserThreadReport(HUMAN, SIMPLE, "Just testing");

                public static final UserThreadReport BOTTI_INTRO = new UserThreadReport(BOTTI, SIMPLE, "Im Botti");

                public static final UserThreadReport CHAOS = new UserThreadReport(BOTTI, NO_CORRECT,
                        "I will bring chaos to this world");

                public static final UserThreadReport DESTROY = new UserThreadReport(BOTTI, FULL,
                        "Seek and destroy every post");

                public static final UserThreadReport REMAINS = new UserThreadReport(BOTTI, SPAM,
                        "Until no one remains");

                public static final UserThreadReport REAL = new UserThreadReport(HUMAN, SPAM, "Real spam");

                private static void setup() {
                    setWithReflection(UserThreadReport.class, TESTING, "id", 1L);
                    setWithReflection(Report.class, TESTING, "reportDate", EPOCH_GMT_M3);
                    setWithReflection(Report.class, TESTING, "reportStatus", ReportStatus.Type.OPEN.get());

                    setWithReflection(UserThreadReport.class, BOTTI_INTRO, "id", 2L);
                    setWithReflection(Report.class, BOTTI_INTRO, "reportDate", EPOCH_GMT_M3);
                    setWithReflection(Report.class, BOTTI_INTRO, "reportStatus", ReportStatus.Type.REJECTED.get());

                    setWithReflection(UserThreadReport.class, CHAOS, "id", 3L);
                    setWithReflection(Report.class, CHAOS, "reportDate", EPOCH_GMT_M3);
                    setWithReflection(Report.class, CHAOS, "reportStatus", ReportStatus.Type.REJECTED.get());

                    setWithReflection(UserThreadReport.class, DESTROY, "id", 4L);
                    setWithReflection(Report.class, DESTROY, "reportDate", EPOCH_GMT_M3);
                    setWithReflection(Report.class, DESTROY, "reportStatus", ReportStatus.Type.REJECTED.get());

                    setWithReflection(UserThreadReport.class, REMAINS, "id", 5L);
                    setWithReflection(Report.class, REMAINS, "reportDate", new Date(EPOCH_GMT_M3.getTime() + 1000));
                    setWithReflection(Report.class, REMAINS, "reportStatus", ReportStatus.Type.OPEN.get());

                    setWithReflection(UserThreadReport.class, REAL, "id", 6L);
                    setWithReflection(Report.class, REAL, "reportDate", new Date(EPOCH_GMT_M3.getTime() + 1000));
                    setWithReflection(Report.class, REAL, "reportStatus", ReportStatus.Type.APPROVED.get());
                }
            }

            public class Answers {
                private static final User HUMAN = Preexisting.Users.HUMAN;
                private static final User BOTTI = Preexisting.Users.BOTTI;

                private static final UserAnswer OFFTOPIC = Preexisting.Answers.OFFTOPIC;
                private static final UserAnswer WRONG = Preexisting.Answers.WRONG;
                private static final UserAnswer RIGHT = Preexisting.Answers.RIGHT;

                public static final UserAnswerReport REAL = new UserAnswerReport(HUMAN, OFFTOPIC, "Real spam");
                public static final UserAnswerReport PENDING_REAL = new UserAnswerReport(HUMAN, WRONG, "Also spam");
                public static final UserAnswerReport CHAOS = new UserAnswerReport(BOTTI, RIGHT, "Im BOTTI 😁");

                private static void setup() {
                    setWithReflection(UserAnswerReport.class, REAL, "id", 1L);
                    setWithReflection(Report.class, REAL, "reportDate", EPOCH_GMT_M3);
                    setWithReflection(Report.class, REAL, "reportStatus", ReportStatus.Type.APPROVED.get());

                    setWithReflection(UserAnswerReport.class, PENDING_REAL, "id", 2L);
                    setWithReflection(Report.class, PENDING_REAL, "reportDate", EPOCH_GMT_M3);
                    setWithReflection(Report.class, PENDING_REAL, "reportStatus", ReportStatus.Type.OPEN.get());

                    setWithReflection(UserAnswerReport.class, CHAOS, "id", 3L);
                    setWithReflection(Report.class, CHAOS, "reportDate", EPOCH_GMT_M3);
                    setWithReflection(Report.class, CHAOS, "reportStatus", ReportStatus.Type.REJECTED.get());
                }
            }

            public class Articles {
                private static final User HUMAN = Preexisting.Users.HUMAN;
                private static final User BOTTI = Preexisting.Users.BOTTI;
                private static final UserArticle REPUBLIC_MANIFEST = Preexisting.Articles.REPUBLIC_MANIFEST;
                private static final UserArticle AUTOMATON_WARFARE = Preexisting.Articles.AUTOMATON_WARFARE;

                public static final UserArticleReport REPUBLIC_MANIFEST_REJECTED = new UserArticleReport(1L, BOTTI,
                        "Bzzrt", EPOCH_GMT_M3,
                        ReportStatus.Type.REJECTED.get(), REPUBLIC_MANIFEST);
                public static final UserArticleReport REPUBLIC_MANIFEST_PENDING = new UserArticleReport(2L, BOTTI,
                        "Bzzrt Morp", EPOCH_GMT_M3,
                        ReportStatus.Type.OPEN.get(), REPUBLIC_MANIFEST);
                public static final UserArticleReport AUTOMATON_WARFARE_APPROVED = new UserArticleReport(3L, HUMAN,
                        "Automatons are not allowed", EPOCH_GMT_M3,
                        ReportStatus.Type.APPROVED.get(), AUTOMATON_WARFARE);
            }
        }
    }
}
