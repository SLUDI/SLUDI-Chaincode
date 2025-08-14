package org.example.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.hyperledger.fabric.contract.annotation.DataType;
import org.hyperledger.fabric.contract.annotation.Property;

@Getter
@DataType()
@AllArgsConstructor
public final class CitizenRegistration {

    @Property
    @Setter
    private String userId;

    @Property
    @Setter
    private String publicKeyBase58;

    @Property
    @Setter
    private String fullName;

    @Property
    @Setter
    private String nic;

    @Property
    @Setter
    private String dateOfBirth;

    @Property
    @Setter
    private String fingerprintHash;

    @Property
    @Setter
    private String faceImageHash;

    public CitizenRegistration() {
        // Default constructor
    }
}
