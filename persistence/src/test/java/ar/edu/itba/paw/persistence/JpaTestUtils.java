package ar.edu.itba.paw.persistence;

import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.persistence.EntityManager;

import ar.edu.itba.paw.models.*;

public class JpaTestUtils {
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

        public static void setup() {
            Images.setup();
            Tags.setup();
            Users.setup();
            EmailValidations.setup();
            Communities.setup();
            Articles.setup();
            Threads.setup();
            Answers.setup();
            Reports.setup();

            Users.postfix();
            Threads.postfix();
        }

        public class Images {
            public static Image USED;
            public static Image UNUSED;

            private static void setup() {
                USED = new Image(1, "I".getBytes());
                UNUSED = new Image(2, "H".getBytes());
            }
        }

        public class Tags {
            public static Tag TAG;
            public static Tag TAG2;

            private static void setup() {
                TAG = new Tag(1L, "tag1");
                TAG2 = new Tag(2L, "tag2");
            }
        }

        public class Users {
            private static final Image IMAGE = Images.USED;

            public static final String PASSWORD = "123";

            private static final List<Roles> HUMAN_ROLES = List.of(Roles.Type.USER.get(), Roles.Type.ADMIN.get());
            private static final List<Roles> BOT_ROLES = List.of(Roles.Type.BLOCKED.get());
            private static final List<Roles> BOTTI_ROLES = List.of();

            public static User HUMAN;
            public static User BOT;
            public static User BOTTI;

            /**
             * @implNote Doesn't configure the variable `upvoted`
             * @implNote Resets the user's roles on invocation
             */
            private static void setup() {
                HUMAN = new User(1L, "user@itba.edu.ar", PASSWORD, new HashSet<>(HUMAN_ROLES), IMAGE,
                        new HashSet<>(), 10, 1, new HashSet<>(), Languages.Type.ES.get());

                BOT = new User(2L, "bot@itba.edu.ar", PASSWORD, new HashSet<>(BOT_ROLES), null,
                        new HashSet<>(), 5, 2, new HashSet<>(), Languages.Type.ES.get());

                BOTTI = new User(3L, "botti@itba.edu.ar", PASSWORD, new HashSet<>(BOTTI_ROLES), null,
                        new HashSet<>(), 0, 3, new HashSet<>(), Languages.Type.ES.get());
            }

            private static void postfix() {
                HUMAN.addCommunity(Communities.HELLDIVERS);
            }
        }

        public class EmailValidations {
            private static final User HUMAN = Users.HUMAN;
            private static final User BOT = Users.BOT;
            private static final User BOTTI = Users.BOTTI;

            public static EmailValidation EV1;
            public static EmailValidation EV2;
            public static EmailValidation EV3;

            private static void setup() {
                EV1 = new EmailValidation(1L, HUMAN, "abcdefghijk", EPOCH_GMT_M3);
                EV2 = new EmailValidation(2L, BOT, "abcdefg", EPOCH_GMT_M3);
                EV3 = new EmailValidation(3L, BOTTI, "testToken", EPOCH_GMT_M3);
            }
        }

        public class Communities {
            private static final User HUMAN = Users.HUMAN;
            private static final Image IMAGE = Images.USED;
            private static final Set<Tag> TAGS = new HashSet<>(List.of(Tags.TAG, Tags.TAG2));

            public static Community HELLDIVERS;
            public static Community TERMINIDS;
            public static Community AUTOMATONS;

            private static void setup() {
                HELLDIVERS = new Community(1L, HUMAN, IMAGE, "Helldivers", TAGS,
                        "For the republic!", EPOCH_GMT_M3, false, 1, 0, 1);

                TERMINIDS = new Community(2L, HUMAN, IMAGE, "Terminids", TAGS, "Bzzzzzzt!",
                        EPOCH_GMT_M3, false, 0, 1, 0);

                AUTOMATONS = new Community(3L, HUMAN, IMAGE, "Automatons", TAGS,
                        "Meep Morp Zirp Robot!", EPOCH_GMT_M3, true, 0, 0, 1);
            }
        }

        public class Articles {
            private static final User HUMAN = Users.HUMAN;
            private static final User BOTTI = Users.BOTTI;
            private static final Image IMAGE = Images.USED;
            private static final Set<Tag> TAGS = Set.of(Tags.TAG, Tags.TAG2);

            public static UserArticle REPUBLIC_MANIFEST;
            public static UserArticle AUTOMATON_WARFARE;
            public static UserArticle BOTTI_WARFARE;

            private static void setup() {
                REPUBLIC_MANIFEST = new UserArticle(1, HUMAN, "Republic manifest", "Friendly fire will be tolerated!",
                        Set.of(IMAGE), TAGS, Communities.HELLDIVERS, EPOCH_GMT_M3, false);

                AUTOMATON_WARFARE = new UserArticle(2, BOTTI, "Automaton Warfare", "Nova-Prime will be taken back",
                        Set.of(IMAGE), TAGS, Communities.AUTOMATONS, EPOCH_GMT_M3, false);

                BOTTI_WARFARE = new UserArticle(3, BOTTI, "BOTTI domination",
                        "BOTTI will rule the world", Set.of(), Set.of(), Communities.TERMINIDS, EPOCH_GMT_M3, true);
            }
        }

        public class Threads {
            private static final User HUMAN = Users.HUMAN;
            private static final User BOT = Users.BOT;
            private static final Community COMMUNITY = Communities.TERMINIDS;

            public static UserThread SIMPLE;
            public static UserThread NO_CORRECT;
            public static UserThread FULL;
            public static UserThread SPAM;

            private static void setup() {
                SIMPLE = new UserThread(1, HUMAN, "No answer", "Body", new HashSet<>(), new HashSet<>(),
                        null, null, 0, false, EPOCH_GMT_M3, false, 0);

                NO_CORRECT = new UserThread(2, HUMAN, "1 answer", "Body", new HashSet<>(),
                        new HashSet<>(List.of(Tags.TAG)), null, null, 1, false,
                        EPOCH_GMT_M3, false, 0);

                FULL = new UserThread(3, HUMAN, "2 answers and 1 correct", "Body with images and tags",
                        new HashSet<>(List.of(Images.USED)), new HashSet<>(List.of(Tags.TAG, Tags.TAG2)), COMMUNITY,
                        null, 2, false, new Date(EPOCH_GMT_M3.getTime() + 1000), false, 0);

                SPAM = new UserThread(4, BOT, "1 answer = 1 pushup", "Please help me do my homework", new HashSet<>(),
                        new HashSet<>(), null, null, 0, false,
                        new Date(EPOCH_GMT_M3.getTime() + 1000), true, 0);
            }

            private static void postfix() {
                FULL.setCorrect(Answers.RIGHT);
            }
        }

        public class Answers {
            private static final User HUMAN = Users.HUMAN;
            private static final User BOT = Users.BOT;
            private static final User BOTTI = Users.BOTTI;

            private static final UserThread NO_CORRECT = Threads.NO_CORRECT;
            private static final UserThread FULL = Threads.FULL;

            private static final Image IMAGE = Images.USED;

            public static UserAnswer OFFTOPIC;
            public static UserAnswer WRONG;
            public static UserAnswer RIGHT;
            public static UserAnswer INCEPTION;

            private static void setup() {
                OFFTOPIC = new UserAnswer(1, BOT, NO_CORRECT, null, "Off topic", new HashSet<>(), 0, 1,
                        new HashSet<>(List.of(BOTTI)), new HashSet<>(), EPOCH_GMT_M3, true);

                WRONG = new UserAnswer(2, BOT, FULL, null, "Wrong", new HashSet<>(), 0, 1,
                        new HashSet<>(List.of(BOTTI)), new HashSet<>(), EPOCH_GMT_M3, false);

                RIGHT = new UserAnswer(3, HUMAN, FULL, null, "Correct and with images", new HashSet<>(List.of(IMAGE)),
                        0, 3, new HashSet<>(List.of(HUMAN, BOT, BOTTI)), new HashSet<>(),
                        new Date(EPOCH_GMT_M3.getTime() + 1000), false);

                INCEPTION = new UserAnswer(4, BOT, FULL, RIGHT, "Yay!", new HashSet<>(), 1, 0,
                        new HashSet<>(), new HashSet<>(), new Date(EPOCH_GMT_M3.getTime() + 2000), false);

                RIGHT.addReply(INCEPTION);
            }
        }

        public class Reports {
            private static void setup() {
                Threads.setup();
                Answers.setup();
                Articles.setup();
            }

            public class Threads {
                private static final User HUMAN = Users.HUMAN;
                private static final User BOTTI = Users.BOTTI;

                private static final UserThread SIMPLE = Preexisting.Threads.SIMPLE;
                private static final UserThread NO_CORRECT = Preexisting.Threads.NO_CORRECT;
                private static final UserThread FULL = Preexisting.Threads.FULL;
                private static final UserThread SPAM = Preexisting.Threads.SPAM;

                public static UserThreadReport TESTING;
                public static UserThreadReport BOTTI_INTRO;
                public static UserThreadReport CHAOS;
                public static UserThreadReport DESTROY;
                public static UserThreadReport REMAINS;
                public static UserThreadReport REAL;

                private static void setup() {
                    TESTING = new UserThreadReport(1, HUMAN, SIMPLE, "Just testing", EPOCH_GMT_M3,
                            ReportStatus.Type.OPEN.get());

                    BOTTI_INTRO = new UserThreadReport(2, BOTTI, SIMPLE, "Im Botti", EPOCH_GMT_M3,
                            ReportStatus.Type.REJECTED.get());

                    CHAOS = new UserThreadReport(3, BOTTI, NO_CORRECT, "I will bring chaos to this world", EPOCH_GMT_M3,
                            ReportStatus.Type.REJECTED.get());

                    DESTROY = new UserThreadReport(4, BOTTI, FULL, "Seek and destroy every post", EPOCH_GMT_M3,
                            ReportStatus.Type.REJECTED.get());

                    REMAINS = new UserThreadReport(5, BOTTI, SPAM, "Until no one remains",
                            new Date(EPOCH_GMT_M3.getTime() + 1000), ReportStatus.Type.OPEN.get());

                    REAL = new UserThreadReport(6, HUMAN, SPAM, "Real spam", new Date(EPOCH_GMT_M3.getTime() + 1000),
                            ReportStatus.Type.APPROVED.get());
                }
            }

            public class Answers {
                private static final User HUMAN = Users.HUMAN;
                private static final User BOTTI = Users.BOTTI;

                private static final UserAnswer OFFTOPIC = Preexisting.Answers.OFFTOPIC;
                private static final UserAnswer WRONG = Preexisting.Answers.WRONG;
                private static final UserAnswer RIGHT = Preexisting.Answers.RIGHT;

                public static UserAnswerReport REAL;
                public static UserAnswerReport PENDING_REAL;
                public static UserAnswerReport CHAOS;

                private static void setup() {
                    REAL = new UserAnswerReport(1, HUMAN, OFFTOPIC, "Real spam", EPOCH_GMT_M3,
                            ReportStatus.Type.APPROVED.get());

                    PENDING_REAL = new UserAnswerReport(2, HUMAN, WRONG, "Also spam", EPOCH_GMT_M3,
                            ReportStatus.Type.OPEN.get());

                    CHAOS = new UserAnswerReport(3, BOTTI, RIGHT, "Im BOTTI 😁", EPOCH_GMT_M3,
                            ReportStatus.Type.REJECTED.get());
                }
            }

            public class Articles {
                private static final User HUMAN = Users.HUMAN;
                private static final User BOTTI = Users.BOTTI;

                private static final UserArticle REPUBLIC_MANIFEST = Preexisting.Articles.REPUBLIC_MANIFEST;
                private static final UserArticle AUTOMATON_WARFARE = Preexisting.Articles.AUTOMATON_WARFARE;

                public static UserArticleReport REPUBLIC_MANIFEST_REJECTED;
                public static UserArticleReport REPUBLIC_MANIFEST_PENDING;
                public static UserArticleReport AUTOMATON_WARFARE_APPROVED;

                private static void setup() {
                    REPUBLIC_MANIFEST_REJECTED = new UserArticleReport(1L, BOTTI, "Bzzrt", EPOCH_GMT_M3,
                            ReportStatus.Type.REJECTED.get(), REPUBLIC_MANIFEST);

                    REPUBLIC_MANIFEST_PENDING = new UserArticleReport(2L, BOTTI, "Bzzrt Morp", EPOCH_GMT_M3,
                            ReportStatus.Type.OPEN.get(), REPUBLIC_MANIFEST);

                    AUTOMATON_WARFARE_APPROVED = new UserArticleReport(3L, HUMAN, "Automatons are not allowed",
                            EPOCH_GMT_M3, ReportStatus.Type.APPROVED.get(), AUTOMATON_WARFARE);
                }
            }
        }
    }
}
