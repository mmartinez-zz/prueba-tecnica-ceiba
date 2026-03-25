package com.btg.pactual.fondos.infrastructure.repository.dynamodb;

import com.btg.pactual.fondos.domain.model.Transaction;
import com.btg.pactual.fondos.domain.model.TransactionEntity;
import com.btg.pactual.fondos.infrastructure.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbIndex;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
@Profile("aws")
@RequiredArgsConstructor
public class DynamoDBTransactionRepository extends TransactionRepository {
    
    private final DynamoDbEnhancedClient enhancedClient;
    private final DynamoDbTable<TransactionEntity> transactionTable;
    
    public DynamoDBTransactionRepository(DynamoDbEnhancedClient enhancedClient) {
        this.enhancedClient = enhancedClient;
        this.transactionTable = enhancedClient.table("btg-fondos-transactions", TableSchema.fromBean(TransactionEntity.class));
    }
    
    @Override
    public Transaction save(Transaction transaction) {
        if (transaction.getId() == null) {
            transaction.setId(UUID.randomUUID().toString());
        }
        TransactionEntity entity = TransactionEntity.fromTransaction(transaction);
        transactionTable.putItem(entity);
        return transaction;
    }
    
    @Override
    public Optional<Transaction> findById(String id) {
        Key key = Key.builder().partitionValue(id).build();
        TransactionEntity entity = transactionTable.getItem(key);
        return entity != null ? Optional.of(entity.toTransaction()) : Optional.empty();
    }
    
    @Override
    public List<Transaction> findAll() {
        List<Transaction> transactions = new ArrayList<>();
        transactionTable.scan().items().forEach(entity -> transactions.add(entity.toTransaction()));
        return transactions;
    }
    
    @Override
    public List<Transaction> findByClientId(String clientId) {
        DynamoDbIndex<TransactionEntity> index = transactionTable.index("clientId-index");
        
        QueryConditional queryConditional = QueryConditional
                .keyEqualTo(Key.builder().partitionValue(clientId).build());
        
        return index.query(queryConditional)
                .stream()
                .flatMap(page -> page.items().stream())
                .map(TransactionEntity::toTransaction)
                .sorted(Comparator.comparing(Transaction::getTimestamp).reversed())
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Transaction> findByClientIdAndFundId(String clientId, Long fundId) {
        return findByClientId(clientId).stream()
                .filter(transaction -> transaction.getFundId().equals(fundId))
                .collect(Collectors.toList());
    }
}
