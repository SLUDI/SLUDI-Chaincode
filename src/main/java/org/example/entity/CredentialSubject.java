package org.example.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.hyperledger.fabric.contract.annotation.DataType;
import org.hyperledger.fabric.contract.annotation.Property;

@Getter
@DataType()
@AllArgsConstructor
public final class CredentialSubject {

    @Property
    @Setter
    private String id;

    @Property
    @Setter
    private String nic;

    @Property
    @Setter
    private String fullName;

    @Property
    @Setter
    private String dateOfBirth;

    @Property
    @Setter
    private String citizenship;

    @Property
    @Setter
    private String gender;

    @Property
    @Setter
    private String nationality;

    @Property
    @Setter
    private BiometricHashes biometricHashes;

    @Property
    @Setter
    private Address address;

    public CredentialSubject() {
        // Default constructor
    }
}
