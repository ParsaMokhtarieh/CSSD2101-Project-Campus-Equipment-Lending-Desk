import java.util.Objects;

public class Person {

    private String id;
    private String name;

    public Person(String id, String name) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Person ID cannot be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Person name cannot be blank");
        }
        this.id = id.strip();
        this.name = name.strip();
    }
    public String getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    // Two people with the same ID are treated as the same person.
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Person)) {
            return false;
        }
        Person person = (Person) other;
        return id.equalsIgnoreCase(person.id);
    }
    @Override
    public int hashCode() {
        return id.toUpperCase().hashCode();
    }
    @Override
    public String toString() {
        return "Person ID: " + id + " | Name: " + name;
    }
}
