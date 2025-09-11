package org.example.entity;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import org.hyperledger.fabric.contract.annotation.DataType;
import org.hyperledger.fabric.contract.annotation.Property;

@DataType()
@AllArgsConstructor
@JsonPropertyOrder({ "name", "ipfsCid", "fileType" })
public class SupportingDocument {

    @Property
    private String name;

    @Property
    private String ipfsCid;

    @Property
    private String fileType;

    public SupportingDocument() {}
}

