package ch.teko.vibe.entity;

import ch.teko.vibe.model.User;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Row of the table {@code user}: a registered user (REQ 0052 - 0054).
 * <p>
 * Only the salted password hash is stored, never the password itself.
 */
@Entity
@Table(name = "user")
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String firstname;

    private String lastname;

    private String login;

    /** PBKDF2 hash of the password combined with {@link #salt}. */
    private byte[] password;

    /** Random salt, regenerated on every password change. */
    private byte[] salt;

    protected UserEntity() {
        // required by JPA
    }

    public UserEntity(String firstname, String lastname, String login, byte[] passwordHash, byte[] salt) {
        this.firstname = firstname;
        this.lastname = lastname;
        this.login = login;
        setPassword(passwordHash, salt);
    }

    public Integer getId() {
        return id;
    }

    public String getLogin() {
        return login;
    }

    public byte[] getPassword() {
        return password;
    }

    public byte[] getSalt() {
        return salt;
    }

    public final void setPassword(byte[] passwordHash, byte[] salt) {
        this.password = passwordHash;
        this.salt = salt;
    }

    /**
     * @return the API representation, without password and salt
     */
    public User toModel() {
        return new User(id, firstname, lastname, login);
    }
}
