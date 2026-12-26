package software.ulpgc.katas.architecture;

import java.util.List;
import java.util.Optional;

public interface PersonStore {
    Optional<Person> load(int id);
    List<Person> loadAll();
    void add(Person person);
    void add(List<Person> people);

}

