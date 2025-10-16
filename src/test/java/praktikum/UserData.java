package praktikum;

public class UserData {
    private final String email;
    private final String password;
    private final String name;

    public UserData(String email, String password, String name) {
        this.email = email;
        this.password = password;
        this.name = name;
    }

    public static UserData random() {
        int rnd = (int) (Math.random() * 1_000_000);
        String email = "Yana" + rnd + "@mail.ru";
        return new UserData(email, "password" + rnd, "Yana" + rnd);
    }

    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getName() { return name; }
}

