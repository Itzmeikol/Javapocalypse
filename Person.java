/** Abstract parent of Patient and Doctor. Attributes are private; setters validate the data. */
public abstract class Person {
    private String name;
    private int age;
    private String contactNumber;
    private String gender;
    private String email;

    public Person(String name, int age, String contactNumber, String gender, String email) {
        setName(name);
        setAge(age);
        setContactNumber(contactNumber);
        setGender(gender);
        setEmail(email);
    }

    public String getName() { return name; }
    public int getAge() { return age; }
    public String getContactNumber() { return contactNumber; }
    public String getGender() { return gender; }
    public String getEmail() { return email; }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Name cannot be empty.");
        this.name = name.trim();
    }

    public void setAge(int age) {
        if (age < 0 || age > 120)
            throw new IllegalArgumentException("Age must be between 0 and 120.");
        this.age = age;
    }

    public void setContactNumber(String contactNumber) {
        if (contactNumber == null || !contactNumber.trim().matches("\\+?[0-9]{7,13}"))
            throw new IllegalArgumentException("Contact number must contain 7 to 13 digits (e.g. 09171234567).");
        this.contactNumber = contactNumber.trim();
    }

    public void setGender(String gender) {
        if (gender == null || gender.trim().isEmpty())
            throw new IllegalArgumentException("Please select a gender.");
        this.gender = gender.trim();
    }

    public void setEmail(String email) {
        if (email == null || !email.trim().matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$"))
            throw new IllegalArgumentException("Please enter a valid email address.");
        this.email = email.trim();
    }

    /** Every person must be able to describe themselves; subclasses decide how. */
    public abstract String displayInfo();
}
