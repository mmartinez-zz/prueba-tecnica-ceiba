package com.btg.pactual.fondos.infrastructure.repository;

import com.btg.pactual.fondos.domain.model.Client;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
@Profile({"local", "test"})
public class ClientRepository {

    private final Map<String, Client> clients = new ConcurrentHashMap<>();

    public Optional<Client> findById(String id) {
        return Optional.ofNullable(clients.get(id));
    }

    public Optional<Client> findByEmail(String email) {
        return clients.values().stream()
                .filter(client -> client.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    public List<Client> findAll() {
        return new ArrayList<>(clients.values());
    }

    public Client save(Client client) {
        if (client.getId() == null) {
            client.setId(UUID.randomUUID().toString());
        }
        clients.put(client.getId(), client);
        return client;
    }

    public void delete(String id) {
        clients.remove(id);
    }

    public boolean existsByEmail(String email) {
        return clients.values().stream()
                .anyMatch(client -> client.getEmail().equalsIgnoreCase(email));
    }
}
