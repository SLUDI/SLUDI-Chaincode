package org.example.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.hyperledger.fabric.contract.annotation.DataType;
import org.hyperledger.fabric.contract.annotation.Property;

@Getter
@DataType()
@AllArgsConstructor
public final class ProofData {

    @Property
    @Setter
    private String proofType;

    @Property
    @Setter
    private String created;

    @Property
    @Setter
    private String creator;

    @Property
    @Setter
    private String signatureValue;

    public ProofData() {
        // Default constructor
    }
}
