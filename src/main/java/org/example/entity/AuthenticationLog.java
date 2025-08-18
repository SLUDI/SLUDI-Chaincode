/*
 * SPDX-License-Identifier: Apache-2.0
 */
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
@Setter
@DataType()
@AllArgsConstructor
public class AuthenticationLog {

    @Property
    private String id;

    @Property
    private String timestamp;

    @Property
    private String userDID;

    @Property
    private String verifierDID;

    @Property
    private String authType;

    @Property
    private Location location;

    @Property
    private DeviceInfo deviceInfo;

    @Property
    private String result;

    @Property
    private String challengeHash;

    @Property
    private String responseSignature;

    public AuthenticationLog() {
        // Default constructor for serialization
    }
}
