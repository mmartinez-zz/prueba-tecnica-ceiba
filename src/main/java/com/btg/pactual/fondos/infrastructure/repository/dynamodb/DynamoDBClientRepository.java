package com.btg.pactual.fondos.infrastructure.repository.dynamodb;

import com.btg.pactual.fondos.domain.model.Client;
import com.btg.pactual.fondos.domain.model.ClientEntity;
import com.btg.pactual.fondos.infrastructure.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Profile("aws")
@RequiredArgsConstructor
public class DynamoDBClientRepository extends ClientRepository {
    
    private final DynamoDbEnhancedClient enhancedClient;
    private final DynamoDbTable<ClientEntity> clientTable;
    
    public DynamoDBClientRepository(DynamoDbEnhancedClient enhancedClient) {
        this.enhancedClient = enhancedClient;
        this.clientTable = enhancedClient.table("btg-fondos-clients", TableSchema.fromBean(ClientEntity.class));
    }
    
    @Override
    public Optional<Client> findById(String id) {
        Key key = Key.builder().partitionValue(id).build();
        ClientEntity entity = clientTable.getItem(key);
        return entity != null ? Optional.of(entity.toClient()) : Optional.empty();
    }
    
    @Override
    public Optional<Client> findByEmail(String email) {
        return clientTable.scan()
                .items()
                .stream()
                .filter(entity -> entity.getEmail().equalsIgnoreCase(email))
                .findFirst()
                .map(ClientEntity::toClient);
    }
    
    @Override
    public List<Client> findAll() {
        List<Client> clients = new ArrayList<>();
        clientTable.scan().items().forEach(entity -> clients.add(entity.toClient()));
        return clients;
    }
    
    @Override
    public Client save(Client client) {
        if (client.getId() == null) {
            client.setId(UUID.randomUUID().toString());
        }
        ClientEntity entity = ClientEntity.fromClient(client);
        clientTable.putItem(entity);
        return client;
    }
    
    @Override
    public void delete(String id) {
        Key key = Key.builder().partitionValue(id).build();
        clientTable.deleteItem(key);
    }
    
    @Override
    public boolean existsByEmail(String email) {
        return findByEmail(email).isPresent();
    }
}
