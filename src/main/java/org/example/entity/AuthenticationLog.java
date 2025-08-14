/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.example.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.hyperledger.fabric.contract.annotation.DataType;
import org.hyperledger.fabric.contract.annotation.Property;

@Getter
@DataType()
@AllArgsConstructor
public final class AuthenticationLog {

    @Property
    @Setter
    private String id;

    @Property
    @Setter
    private String timestamp;

    @Property
    @Setter
    private String userDID;

    @Property
    @Setter
    private String verifierDID;

    @Property
    @Setter
    private String authType;

    @Property
    @Setter
    private Location location;

    @Property
    @Setter
    private DeviceInfo deviceInfo;

    @Property
    @Setter
    private String result;

    @Property
    @Setter
    private String challengeHash;

    @Property
    @Setter
    private String responseSignature;

    public AuthenticationLog() {
        // Default constructor for serialization
    }
}
