package org.example.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.hyperledger.fabric.contract.annotation.DataType;
import org.hyperledger.fabric.contract.annotation.Property;

@Getter
@DataType()
@AllArgsConstructor
public final class TransactionRecode {

    @Property
    @Setter
    private String transactionId;

    @Property
    @Setter
    private Long blockNumber;

    @Property
    @Setter
    private String timestamp;
}
