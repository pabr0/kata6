package software.ulpgc.katas;

import software.ulpgc.katas.architecture.Person;
import software.ulpgc.katas.architecture.PersonStore;
import software.ulpgc.katas.infraestructure.SqlitePersonStore;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;

public class Main {
    static void main() throws IOException {
        try (PersonStore store = SqlitePersonStore.createWith(new File("db/people.db"))) {
            for (Person person : store.loadAll()) {
                System.out.println(person);
            }
            System.out.println("id 3 -> " + store.load(3));
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        }
    }
}
