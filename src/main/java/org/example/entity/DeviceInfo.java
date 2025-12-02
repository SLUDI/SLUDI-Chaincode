/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.example.entity;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.hyperledger.fabric.contract.annotation.DataType;
import org.hyperledger.fabric.contract.annotation.Property;

@Getter
@Setter
@AllArgsConstructor
@DataType()
@JsonPropertyOrder({
        "deviceId", "platform", "appVersion"
})
public class DeviceInfo {

    @Property
    private String deviceId;

    @Property
    private String platform;

    @Property
    private String appVersion;

    public DeviceInfo() {
        // Default constructor
    }
}
