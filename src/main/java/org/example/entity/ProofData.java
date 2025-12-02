package org.example.entity;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hyperledger.fabric.contract.annotation.DataType;
import org.hyperledger.fabric.contract.annotation.Property;

/**
 * ProofData class - Represents cryptographic proof for DID operations
 * Uses explicit JSON property ordering to ensure deterministic serialization
 * across all endorsing peers in the blockchain network
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@DataType()
@JsonPropertyOrder({
        "proofType",
        "created",
        "creator",
        "issuerDid",
        "signatureValue"
})
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProofData {

    @Property
    private String proofType;

    @Property
    private String created;

    @Property
    private String creator;

    @Property
    private String issuerDid;

    @Property
    private String signatureValue;

    /**
     * Validates proof data for required fields
     */
    public boolean isValid() {
        return proofType != null && !proofType.isEmpty()
                && created != null && !created.isEmpty()
                && creator != null && !creator.isEmpty()
                && issuerDid != null && !issuerDid.isEmpty()
                && signatureValue != null && !signatureValue.isEmpty();
    }

    @Override
    public String toString() {
        return "ProofData{" +
                "proofType='" + proofType + '\'' +
                ", created='" + created + '\'' +
                ", creator='" + creator + '\'' +
                ", issuerDid='" + issuerDid + '\'' +
                ", signatureValue='" + signatureValue + '\'' +
                '}';
    }
}
