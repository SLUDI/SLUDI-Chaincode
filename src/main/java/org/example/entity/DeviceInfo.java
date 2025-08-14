package org.example.entity;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.hyperledger.fabric.contract.annotation.DataType;
import org.hyperledger.fabric.contract.annotation.Property;

@Getter
@DataType()
@AllArgsConstructor
public final class DeviceInfo {

    @Property
    @Setter
    private String deviceId;

    @Property
    @Setter
    private String platform;

    @Property
    @Setter
    private String appVersion;

    public DeviceInfo() {
        // Default constructor
    }
}
