/**
 * Represents a person in the theme park. This is the shared foundation for
 * both {@link Staff} and {@link Visitor}. A person is identified by a numeric
 * ID, has a name, and has an age.
 *
 * <p>This class is <em>abstract</em> because a "generic person" with no role
 * does not make sense inside the park's domain. The common state (ID, name,
 * age) lives here so that it is written once and shared by every concrete
 * kind of person, while subclasses add the details specific to their role.</p>
 *
 * <p>Data access is controlled: fields are {@code private final} so they can
 * only be set through the constructors, which validate their arguments and
 * refuse to build an object that would be in an invalid state.</p>
 *
 * @author Haizhuang Zhao
 * @version 1.0
 */
public abstract class Person {

    /** The numeric identifier of this person. Must contain digits only. */
    private final String id;

    /** The display name of this person. */
    private final String name;

    /** The age of this person in whole years. Must be non-negative. */
    private final int age;

    /**
     * Constructs a person with all details supplied.
     *
     * @param id   the numeric identifier; must be non-blank and digits only
     * @param name the person's name; must be non-blank
     * @param age  the person's age; must be non-negative
     * @throws IllegalArgumentException if any argument is invalid
     */
    protected Person(String id, String name, int age) {
        if (id == null || !id.matches("[0-9]+")) {
            throw new IllegalArgumentException("ID must contain digits only: " + id);
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name must not be blank.");
        }
        if (age < 0) {
            throw new IllegalArgumentException("Age must not be negative: " + age);
        }
        this.id = id;
        this.name = name.trim();
        this.age = age;
    }

    /**
     * Returns this person's numeric identifier.
     *
     * @return the identifier
     */
    public String getId() {
        return id;
    }

    /**
     * Returns this person's name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns this person's age in whole years.
     *
     * @return the age
     */
    public int getAge() {
        return age;
    }

    /**
     * Returns a readable, single-line description of this person. Subclasses
     * append their role-specific details so that printing an object reveals
     * everything about it.
     *
     * @return a human-readable summary
     */
    @Override
    public String toString() {
        return getClass().getSimpleName() + " [id=" + id + ", name=" + name + ", age=" + age;
    }
}
