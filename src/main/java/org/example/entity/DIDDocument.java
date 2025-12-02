package org.example.entity;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.hyperledger.fabric.contract.annotation.DataType;
import org.hyperledger.fabric.contract.annotation.Property;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
@AllArgsConstructor
@DataType()
@JsonPropertyOrder({
        "id", "didVersion", "didCreated", "didUpdated", "publicKeys",
        "authentication", "services", "status", "proof", "blockchainTxId", "blockNumber"
})
public class DIDDocument {

    @Property
    private String id;

    @Property
    private String didVersion;

    @Property
    private String didCreated;

    @Property
    private String didUpdated;

    @Property
    private List<PublicKeys> publicKeys;

    @Property
    private List<String> authentication;

    @Property
    private List<Services> services;

    @Property
    private String status;

    @Property
    private ProofData proof;

    @Property
    private String blockchainTxId;

    @Property
    private Long blockNumber;

    /**
     * Default constructor - initializes all collections to empty lists
     */
    public DIDDocument() {
        this.publicKeys = new ArrayList<>();
        this.authentication = new ArrayList<>();
        this.services = new ArrayList<>();
    }

    /**
     * Full constructor - Single consolidated constructor to avoid confusion
     * All parameters are explicitly defined and null-safe
     */
    public DIDDocument(
            String didId,
            String initialDIDVersion,
            String didCreated,
            String didUpdated,
            List<PublicKeys> publicKeys,
            List<String> authentication,
            List<Services> services,
            String status,
            ProofData proof,
            String txId,
            long blockNumber) {

        this.id = Objects.requireNonNull(didId, "DID ID cannot be null");
        this.didVersion = Objects.requireNonNull(initialDIDVersion, "DID Version cannot be null");
        this.didCreated = Objects.requireNonNull(didCreated, "DID Created timestamp cannot be null");
        this.didUpdated = Objects.requireNonNull(didUpdated, "DID Updated timestamp cannot be null");

        // Null-safe initialization of collections
        this.publicKeys = publicKeys != null ? new ArrayList<>(publicKeys) : new ArrayList<>();
        this.authentication = authentication != null ? new ArrayList<>(authentication) : new ArrayList<>();
        this.services = services != null ? new ArrayList<>(services) : new ArrayList<>();

        this.status = Objects.requireNonNull(status, "Status cannot be null");
        this.proof = Objects.requireNonNull(proof, "Proof cannot be null");
        this.blockchainTxId = Objects.requireNonNull(txId, "Transaction ID cannot be null");
        this.blockNumber = blockNumber;
    }

    /**
     * Validates the DID document for consistency
     * @return true if document is valid
     */
    public boolean isValid() {
        return id != null && !id.isEmpty()
                && didVersion != null && !didVersion.isEmpty()
                && didCreated != null && !didCreated.isEmpty()
                && didUpdated != null && !didUpdated.isEmpty()
                && authentication != null && !authentication.isEmpty()
                && services != null
                && status != null && !status.isEmpty()
                && proof != null
                && blockchainTxId != null && !blockchainTxId.isEmpty()
                && blockNumber >= 0;
    }

    @Override
    public String toString() {
        return "DIDDocument{" +
                "id='" + id + '\'' +
                ", didVersion='" + didVersion + '\'' +
                ", didCreated='" + didCreated + '\'' +
                ", didUpdated='" + didUpdated + '\'' +
                ", publicKeys=" + publicKeys.size() +
                ", authentication=" + authentication.size() +
                ", services=" + services.size() +
                ", status='" + status + '\'' +
                ", blockchainTxId='" + blockchainTxId + '\'' +
                ", blockNumber=" + blockNumber +
                '}';
    }
}
