package ru.edu.pr08;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Хранилище импортированных клиентов по уникальному ИНН.
 */
public class ClientRepository {

    private final Map<String, Client> data = new HashMap<>();

    public void save(Client c) {
        data.put(c.inn(), c);
    }

    public Client findByInn(String inn) {
        return data.get(inn);
    }

    public int size() {
        return data.size();
    }

    public List<Client> findAll() {
        return new ArrayList<>(data.values());
    }
}
