package xyz.lastcoderslab.jnotes.entity;
import java.time.LocalDateTime;
import java.util.Objects;
public class Note implements Comparable<Note>{
    private String title;
    private Integer number;
    private LocalDateTime date;
    private Note (Builder builder) {
        this.title = builder.title;
        this.number = builder.number;
        this.date = builder.date;
    }

    public String getTitle() {
        return title;
    }

    public Integer getNumber() {
        return number;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public static Builder builder () {
        return new Builder();
    }

    public static class Builder {
        private String title;
        private Integer number;
        private LocalDateTime date;

        public Builder title(String title) {
            this.title = title;
            return this;
        }
        public Builder number(Integer number) {
            this.number = number;
            return this;
        }
        public Builder date(LocalDateTime date) {
            this.date = date;
            return this;
        }
        public Note build() {
            return new Note(this);
        }
    }
    @Override
    public int compareTo(Note note) {
        int cmp = this.title.compareTo(note.title);
        if (cmp != 0) return cmp;

        cmp = this.number.compareTo(note.number);
        if(cmp != 0) return cmp;

        return this.date.compareTo(note.date);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }

        Note note = (Note) other;
        return Objects.equals(title, note.title)
                && Objects.equals(number, note.number)
                && Objects.equals(date, note.date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, number, date);
    }

    @Override
    public String toString() {
        return "Note{" +
                "title='" + title + '\'' +
                ", number=" + number +
                ", date=" + date +
                '}';
    }
}
