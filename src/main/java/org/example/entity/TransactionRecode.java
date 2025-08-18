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
public class TransactionRecode {

    @Property
    private String transactionId;

    @Property
    private Long blockNumber;

    @Property
    private String timestamp;
}
