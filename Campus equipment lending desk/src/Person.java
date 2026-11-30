import java.util.Objects;

public class Person {

    // A person is identified using their unique ID.
    // These fields cannot be changed after construction.
    private final String id;
    private final String name;

    // TODO (leave name here: ):
    // Add additional person information if required.
    // Possible additions could include contact information,
    // account information, or other user-related data.

    // Constructor creates a person using their ID and name.
    public Person(String id, String name) {

        // Validate both fields before assigning them.
        // Invalid data should not be allowed into the system.
        this.id = validateText(id, "Person ID");
        this.name = validateText(name, "Person name");
    }

    // Shared validation helper for the ID and name.
    private String validateText(String value, String fieldName) {

        // Reject null and blank strings.
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be blank.");
        }

        // Remove unnecessary leading and trailing spaces.
        return value.strip();
    }

    // Getters allow other classes to access person information.
    // They do not allow the values to be modified.
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    // equals() determines whether two Person objects represent
    // the same person.
    //
    // The ID is used instead of the name because different people
    // can have the same name, while IDs should be unique.
    @Override
    public boolean equals(Object object) {

        // An object is equal to itself.
        if (this == object) {
            return true;
        }

        // If the other object is not a Person, they cannot be equal.
        if (!(object instanceof Person other)) {
            return false;
        }

        // Two Person objects are considered equal if their IDs match.
        return id.equals(other.id);
    }

    // hashCode() must be consistent with equals().
    // If two people have the same ID and are equal, they must
    // produce the same hash code.
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    // Returns a readable representation for console output.
    @Override
    public String toString() {
        return "Person{" + "id='" + id + '\'' + ", name='" + name + '\'' + '}';
    }
}