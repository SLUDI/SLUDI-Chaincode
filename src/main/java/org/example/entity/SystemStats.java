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
        "totalDIDs", "activeDIDs", "totalCredentials", "activeCredentials",
        "revokedCredentials", "blockHeight", "lastUpdated"
})
public class SystemStats {

    @Property
    private int totalDIDs;

    @Property
    private int activeDIDs;

    @Property
    private int totalCredentials;

    @Property
    private int activeCredentials;

    @Property
    private int revokedCredentials;

    @Property
    private long blockHeight;

    @Property
    private String lastUpdated;

    public SystemStats() {
        // Default constructor
    }
}
