package ar.edu.itba.paw.models;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Locale;
import java.util.Objects;

@Entity
@NoArgsConstructor(access = AccessLevel.PACKAGE)
@Table(name = "languages")
public class Languages implements Identified<Long> {
    @Id
    @Column
    private long id;

    @Column(unique = true, columnDefinition = "VARCHAR(10)")
    private String language;

    private Languages(final long id, final String language) {
        this.id = id;
        this.language = language;
    }

    @Override
    public String toString() {
        return language;
    }

    @Override
    public Long getId() {
        return id;
    }

    public String getLanguage() {
        return language;
    }

    public String getExtendedLanguage() {
        return Languages.Type
                .fromLanguageCode(Locale.forLanguageTag(language))
                .getLanguageExtended();
    }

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
        ES(1, "es", "Español"), EN(2, "en", "English");

        private final Languages languages;
        private final String extendedLanguage;

        Type(final long id, final String language, String extendedLanguage) {
            this.extendedLanguage = extendedLanguage;
            this.languages = new Languages(id, language);
        }

        public Languages get() {
            return languages;
        }

        public String getLanguageExtended() {
            return extendedLanguage;
        }

        @Override
        public String toString() {
            return languages.toString();
        }

        public static Type fromLanguageCode(final Locale locale) {
            return fromLanguageCode(locale.getLanguage());
        }

        public static Type fromLanguageCode(final String name) {
            try {
                return Type.valueOf(name.toUpperCase());
            } catch (IllegalArgumentException e) {
                return ES;
            }
        }
    }
}
