package org.example.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.hyperledger.fabric.contract.annotation.DataType;
import org.hyperledger.fabric.contract.annotation.Property;

@Getter
@DataType()
@AllArgsConstructor
public final class Services {

    @Property
    @Setter
    private String id;

    @Property
    @Setter
    private String type;

    @Property
    @Setter
    private String serviceEndpoint;

    public Services() {
        // Default constructor
    }
}
