package org.example.entity;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.hyperledger.fabric.contract.annotation.DataType;
import org.hyperledger.fabric.contract.annotation.Property;

@Getter
@DataType()
@AllArgsConstructor
public final class SystemStats {

    @Property
    @Setter
    private int totalDIDs;

    @Property
    @Setter
    private int activeDIDs;

    @Property
    @Setter
    private int totalCredentials;

    @Property
    @Setter
    private int activeCredentials;

    @Property
    @Setter
    private int revokedCredentials;

    @Property
    @Setter
    private String lastUpdated;

    public SystemStats() {
        // Default constructor
    }
}
