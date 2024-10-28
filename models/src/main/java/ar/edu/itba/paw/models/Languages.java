package ar.edu.itba.paw.models;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Locale;
import java.util.Objects;

@Entity
@Table(name = "languages")
public class Languages implements Identified<Long> {
    @Id
    @Column
    private long id;

    @Column(unique = true, columnDefinition = "VARCHAR(10)")
    private String language;

    @SuppressWarnings("unused")
    Languages(){
        //Happy Hibernate noises
    }

    private Languages(final long id, final String language) {
        this.id = id;
        this.language = language;
    }

    @Override
    public String toString() {return language;}

    @Override
    public Long getId() {return id;}

    @Override
    public boolean equals(final Object obj) {
        if (this == obj)
            return true;

        if (!(obj instanceof Languages other))
            return false;

        return Objects.equals(id, other.getId()) &&
                Objects.equals(language, other.language);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, language);
    }

    public enum Type {
        SPANISH(1, "es"), ENGLISH(2, "en");

        private final Languages languages;

        Type(final long id, final String language) {
            this.languages = new Languages(id, language);
        }

        public Languages get() {
            return languages;
        }

        @Override
        public String toString() {
            return languages.toString();
        }

        public static Type fromLanguageCode(Locale locale) {
            try {
                return Type.valueOf(locale.getLanguage());
            } catch (IllegalArgumentException e) {
                return SPANISH;
            }
        }
    }
}
