/*
 * SPDX-License-Identifier: Apache-2.0
 */
package org.example.contract;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.google.protobuf.Timestamp;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.security.MessageDigest;

import org.example.entity.*;
import org.hyperledger.fabric.contract.Context;
import org.hyperledger.fabric.contract.ContractInterface;
import org.hyperledger.fabric.contract.annotation.Contact;
import org.hyperledger.fabric.contract.annotation.Contract;
import org.hyperledger.fabric.contract.annotation.Default;
import org.hyperledger.fabric.contract.annotation.Info;
import org.hyperledger.fabric.contract.annotation.License;
import org.hyperledger.fabric.contract.annotation.Transaction;
import org.hyperledger.fabric.shim.ChaincodeException;
import org.hyperledger.fabric.shim.ChaincodeStub;
import org.hyperledger.fabric.shim.ledger.KeyValue;
import org.hyperledger.fabric.shim.ledger.QueryResultsIterator;

import com.owlike.genson.Genson;

@Contract(name = "sludi", info = @Info(title = "SLUDI Digital Identity System", description = "Sri Lankan Universal Digital Identity Management System", version = "1.0.0", license = @License(name = "Apache 2.0 License", url = "http://www.apache.org/licenses/LICENSE-2.0.html"), contact = @Contact(email = "info@sludi.gov.lk", name = "SLUDI Development Team", url = "https://sludi.gov.lk")))
@Default
public final class SLUDIContract implements ContractInterface {

    private final Genson genson = new Genson();

    private enum SLUDIErrors {
        DID_NOT_FOUND,
        DID_ALREADY_EXISTS,
        DELETE_FAILED,
        CREDENTIAL_NOT_FOUND,
        CREDENTIAL_ALREADY_EXISTS,
        INVALID_DATA,
        UNAUTHORIZED_ACCESS,
        CREDENTIAL_REVOKED,
        VERIFICATION_FAILED,
        INVALID_INPUT,
        DESERIALIZATION_ERROR,
        INVALID_CREDENTIAL_STATUS,
        CREDENTIAL_EXPIRED,
        INVALID_DATE_FORMAT,
        INVALID_CREDENTIAL_DATA
    }

    /**
     * Initial DID version
     */
    private final String initialDIDVersion = "1.0";

    private static final String SIGNATURE_ALGORITHM = "Ed25519";
    private static final String PROOF_TYPE = "Ed25519Signature2018";

    /**
     * Initialize the ledger with default government issuer DID
     *
     * @param ctx the transaction context
     */
    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public void InitLedger(final Context ctx) {
        // Use a fixed timestamp instead of Instant.now()
        String timestamp = "2025-01-01T00:00:00.000Z";

        // Create Government Issuer DID
        List<PublicKeys> govPublicKeys = new ArrayList<>();
        govPublicKeys.add(new PublicKeys("did:sludi:government789#key-1",
                "Ed25519VerificationKey2018",
                "did:sludi:government789",
                "H3C2AVvLMv6gmMNam3uVAjZpfkcJCwDwnZn6z3wXmqPV"));

        List<String> govAuth = new ArrayList<>();
        govAuth.add("did:sludi:government789#key-1");

        List<Services> govServices = new ArrayList<>();
        govServices.add(new Services("did:sludi:government789#credential-service",
                "CredentialIssuerService",
                "https://sludi.gov.lk/credentials"));

        ProofData govProof = new ProofData("Ed25519Signature2018",
                timestamp,
                "did:sludi:government789#key-1",
                "did:sludi:government789",
                "eyJhbGciOiJFZERTQSIsImI2NCI6ZmFsc2UsImNyaXQiOlsiYjY0Il19...");

        DIDDocument govDID = new DIDDocument("did:sludi:government789",
                initialDIDVersion,
                timestamp, // Use fixed timestamp
                timestamp, // Use fixed timestamp
                govPublicKeys,
                govAuth,
                govServices,
                "active",
                govProof,
                "tx1234567890", // Example transaction ID
                1L); // Example block number

        putDID(ctx, govDID);
    }

    /**
     * Register a new citizen with DID creation
     *
     * @param ctx        the transaction context
     * @param didId      the DID of citizen
     * @param createTime the Creation time
     * @param proofJson  the Proof of Data
     */
    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public DIDDocument CreateDID(
            final Context ctx,
            final String didId,
            final String createTime,
            final String proofJson) {

        try {
            // Validate inputs
            if (didId == null || didId.isEmpty()) {
                throw new ChaincodeException("DID ID cannot be empty", SLUDIErrors.INVALID_INPUT.toString());
            }

            if (DIDExists(ctx, didId)) {
                throw new ChaincodeException("DID already exists: " + didId, SLUDIErrors.DID_ALREADY_EXISTS.toString());
            }

            // Deserialize proof JSON
            ObjectMapper mapper = new ObjectMapper();
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            ProofData proof = mapper.readValue(proofJson, ProofData.class);

            String nowTime = ctx.getStub().getTxTimestamp().toString();

            String txId = ctx.getStub().getTxId();
            if (txId == null || txId.isEmpty()) {
                throw new ChaincodeException("Unable to retrieve transaction ID", SLUDIErrors.INVALID_INPUT.toString());
            }

            // Get block number deterministically
            long blockNumber = ctx.getStub().getTxTimestamp().getEpochSecond();

            // Public Keys
            List<PublicKeys> publicKeys = new ArrayList<>();

            // Authentication
            List<String> authentication = new ArrayList<>();
            authentication.add(didId + "#key-1");

            // Services
            List<Services> services = new ArrayList<>();
            services.add(new Services(
                    didId + "#credential-repository",
                    "CredentialRepositoryService",
                    "https://sludi.gov.lk/credentials"));

            // Create DID document
            DIDDocument didDoc = new DIDDocument(
                    didId,
                    initialDIDVersion,
                    createTime,
                    nowTime,
                    publicKeys,
                    authentication,
                    services,
                    "active",
                    proof,
                    txId,
                    blockNumber);

            return putDID(ctx, didDoc);

        } catch (JsonProcessingException e) {
            throw new ChaincodeException("Invalid proof JSON format: " + e.getMessage(),
                    SLUDIErrors.INVALID_INPUT.toString());
        } catch (Exception e) {
            throw new ChaincodeException("Failed to create DID: " + e.getMessage(),
                    SLUDIErrors.INVALID_INPUT.toString());
        }
    }

    /**
     * Delete an existing DID document
     *
     * @param ctx   the transaction context
     * @param didId the DID identifier to delete
     */
    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public String DeleteDID(final Context ctx, final String didId) {
        try {
            // Check if DID exist
            if (!DIDExists(ctx, didId)) {
                throw new ChaincodeException(
                        "DID not found: " + didId,
                        SLUDIErrors.DID_NOT_FOUND.toString());
            }

            // Delete DID from ledger
            ctx.getStub().delState(didId);

            // Record transaction info
            String txId = ctx.getStub().getTxId();
            long blockNumber = ctx.getStub().getTxTimestamp().getEpochSecond();

            return String.format(
                    "DID %s deleted successfully. TxID: %s, Block: %d",
                    didId, txId, blockNumber);

        } catch (Exception e) {
            throw new ChaincodeException(
                    "Failed to delete DID: " + e.getMessage(),
                    SLUDIErrors.DELETE_FAILED.toString());
        }
    }

    /**
     * Issue a verifiable credential
     *
     * @param ctx                     the transaction context
     * @param subjectDID              DID of the credential subject
     * @param issuerDID               DID of issue org
     * @param credentialType          type of credential (NIC, Passport, etc.)
     * @param supportingDocumentsJson List of hash values supportingDocuments
     * @param credentialSubjectHash   hash value of credentialSubject
     * @param proofJson               Proof of Data
     * @return the issued verifiable credential
     */
    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public VerifiableCredential IssueCredential(
            final Context ctx,
            final String credentialId,
            final String subjectDID,
            final String issuerDID,
            final String credentialType,
            final String supportingDocumentsJson,
            final String credentialSubjectHash,
            final String expirationDate,
            final String proofJson) {

        try {
            // Deserialize proof JSON
            ObjectMapper mapper = new ObjectMapper();
            ProofData proof = mapper.readValue(proofJson, ProofData.class);

            List<SupportingDocument> supportingDocuments = null;
            supportingDocuments = Arrays.asList(
                    mapper.readValue(supportingDocumentsJson, SupportingDocument[].class));
            // Verify that the subject DID exist
            if (!DIDExists(ctx, subjectDID)) {
                throw new ChaincodeException(
                        "Subject DID does not exist",
                        SLUDIErrors.DID_NOT_FOUND.toString());
            }

            // Context and type
            List<String> context = List.of(
                    "https://www.w3.org/2018/credentials/v1",
                    "https://sludi.gov.lk/contexts/identity/v1");

            // Current time and transaction info
            String nowTime = getNowTime(ctx);
            String txId = ctx.getStub().getTxId();
            long blockNumber = ctx.getStub().getTxTimestamp().getEpochSecond();

            // Create credential
            VerifiableCredential credential = new VerifiableCredential(
                    context,
                    credentialId,
                    credentialType,
                    issuerDID,
                    nowTime,
                    expirationDate,
                    subjectDID,
                    credentialSubjectHash,
                    "active",
                    proof,
                    nowTime,
                    nowTime,
                    txId,
                    blockNumber);

            credential.setSupportingDocuments(supportingDocuments);

            return putCredential(ctx, credential);

        } catch (Exception e) {
            throw new ChaincodeException(
                    "Failed to issue credential: " + e.getMessage(),
                    SLUDIErrors.INVALID_CREDENTIAL_DATA.toString());
        }
    }

    /**
     * Read a DID document from the ledger
     *
     * @param ctx   the transaction context
     * @param didId the DID identifier
     * @return the DID document
     */
    @Transaction(intent = Transaction.TYPE.EVALUATE)
    public DIDDocument ReadDID(
            final Context ctx,
            final String didId) {
        String didJSON = ctx.getStub().getStringState("DID_" + didId);

        if (didJSON == null || didJSON.isEmpty()) {
            String errorMessage = String.format("DID %s does not exist", didId);
            throw new ChaincodeException(errorMessage, SLUDIErrors.DID_NOT_FOUND.toString());
        }

        return genson.deserialize(didJSON, DIDDocument.class);
    }

    /**
     * Read a verifiable credential from the ledger
     *
     * @param ctx          the transaction context
     * @param credentialId the credential identifier
     * @return the verifiable credential
     */
    @Transaction(intent = Transaction.TYPE.EVALUATE)
    public VerifiableCredential ReadCredential(final Context ctx, final String credentialId) {
        // Input validation
        if (credentialId == null || credentialId.trim().isEmpty()) {
            throw new ChaincodeException("Credential ID cannot be null or empty", SLUDIErrors.INVALID_INPUT.toString());
        }

        // Read credential from state
        String credentialJSON = ctx.getStub().getStringState("CREDENTIAL_" + credentialId);
        if (credentialJSON == null || credentialJSON.isEmpty()) {
            String errorMessage = String.format("Credential %s does not exist", credentialId);
            throw new ChaincodeException(errorMessage, SLUDIErrors.CREDENTIAL_NOT_FOUND.toString());
        }

        // Deserialize credential
        VerifiableCredential credential;
        try {
            credential = genson.deserialize(credentialJSON, VerifiableCredential.class);
        } catch (Exception e) {
            throw new ChaincodeException(
                    String.format("Failed to deserialize credential %s: %s", credentialId, e.getMessage()),
                    SLUDIErrors.DESERIALIZATION_ERROR.toString());
        }

        // Check credential status
        if (!"active".equals(credential.getStatus())) {
            throw new ChaincodeException(
                    String.format("Credential %s is not active. Current status: %s", credentialId,
                            credential.getStatus()),
                    SLUDIErrors.INVALID_CREDENTIAL_STATUS.toString());
        }

        // Verify issuer information exists
        if (credential.getIssuer() == null || credential.getIssuer().trim().isEmpty()) {
            throw new ChaincodeException(
                    String.format("Credential %s has invalid issuer information", credentialId),
                    SLUDIErrors.INVALID_CREDENTIAL_DATA.toString());
        }

        return credential;
    }

    /**
     * Get all credentials for a specific DID
     *
     * @param ctx        the transaction context
     * @param subjectDID the DID of the credential subject
     * @return list of credentials
     */
    @Transaction(intent = Transaction.TYPE.EVALUATE)
    public String GetCredentialsByDID(
            final Context ctx,
            final String subjectDID) {

        ChaincodeStub stub = ctx.getStub();
        List<VerifiableCredential> credentials = new ArrayList<>();

        QueryResultsIterator<KeyValue> results = stub.getStateByRange("CREDENTIAL_", "CREDENTIAL_~");

        for (KeyValue result : results) {
            try {
                VerifiableCredential credential = genson.deserialize(result.getStringValue(),
                        VerifiableCredential.class);

                if (credential != null && subjectDID.equals(credential.getSubjectDID())) {
                    credentials.add(credential);
                }
            } catch (Exception e) {
                // Log the error but continue processing other results
                System.err.println("Error deserializing credential: " + e.getMessage());
            }
        }

        // Return as JSON string to avoid serialization issues
        return genson.serialize(credentials);
    }

    /**
     * Revoke a verifiable credential
     *
     * @param ctx          the transaction context
     * @param credentialId the credential identifier
     * @param reason       reason for revocation
     * @return success message
     */
    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public VerifiableCredential RevokeCredential(final Context ctx, final String credentialId, final String reason) {
        VerifiableCredential credential = ReadCredential(ctx, credentialId);

        if (credential == null) {
            throw new ChaincodeException("Credential not found");
        }

        if ("revoked".equals(credential.getStatus())) {
            throw new ChaincodeException("Credential already revoked", SLUDIErrors.CREDENTIAL_REVOKED.toString());
        }

        String nowTime = getNowTime(ctx);

        // Get transaction ID and block number
        String txId = ctx.getStub().getTxId();
        long blockNumber = ctx.getStub().getTxTimestamp().getEpochSecond();

        credential.setStatus("revoked");
        credential.setRevokedBy(ctx.getClientIdentity().getId());
        credential.setRevocationReason(reason);
        credential.setRevokedAt(nowTime);
        credential.setRevocationTxId(txId);
        credential.setRevocationBlockNumber(blockNumber);
        return putCredential(ctx, credential);
    }

    /**
     * Check if DID exist
     *
     * @param ctx   the transaction context
     * @param didId the DID identifier
     * @return boolean indicating existence
     */
    @Transaction(intent = Transaction.TYPE.EVALUATE)
    public boolean DIDExists(final Context ctx, final String didId) {
        String didJSON = ctx.getStub().getStringState("DID_" + didId);
        return (didJSON != null && !didJSON.isEmpty());
    }

    /**
     * Check if credential exists
     *
     * @param ctx          the transaction context
     * @param credentialId the credential identifier
     * @return boolean indicating existence
     */
    @Transaction(intent = Transaction.TYPE.EVALUATE)
    public boolean CredentialExists(final Context ctx, final String credentialId) {
        String credentialJSON = ctx.getStub().getStringState("CREDENTIAL_" + credentialId);
        return (credentialJSON != null && !credentialJSON.isEmpty());
    }

    /**
     * Deactivate a DID document
     *
     * @param ctx   the transaction context
     * @param didId the DID identifier
     * @return success message
     */
    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public String DeactivateDID(final Context ctx, final String didId) {
        DIDDocument didDoc = ReadDID(ctx, didId);

        if ("deactivated".equals(didDoc.getStatus())) {
            throw new ChaincodeException("DID already deactivated", SLUDIErrors.DID_NOT_FOUND.toString());
        }

        didDoc.setStatus("deactivated");
        didDoc.setDidUpdated(getNowTime(ctx));

        putDID(ctx, didDoc);

        return "DID deactivated successfully";
    }

    /**
     * Update DID document (for key rotation, service updates, etc.)
     *
     * @param ctx                the transaction context
     * @param didId              the DID identifier
     * @param newPublicKeyBase58 new public key
     * @param serviceEndpoint    new service endpoint
     * @return updated DID document
     */
    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public DIDDocument UpdateDIDPublicKey(final Context ctx, final String didId, final String newPublicKeyBase58,
            final String serviceEndpoint) {
        DIDDocument didDoc = ReadDID(ctx, didId);

        if (!"active".equals(didDoc.getStatus())) {
            throw new ChaincodeException("Cannot update inactive DID", SLUDIErrors.UNAUTHORIZED_ACCESS.toString());
        }

        // Update public key if provided
        if (newPublicKeyBase58 != null && !newPublicKeyBase58.isEmpty()) {
            List<PublicKeys> publicKeys = didDoc.getPublicKeys();
            if (publicKeys == null) {
                publicKeys = new ArrayList<>();
                didDoc.setPublicKeys(publicKeys);
            }

            // If publicKeys list is empty, create a new PublicKeys entry
            if (publicKeys.isEmpty()) {
                // Create new PublicKeys object with all required fields
                PublicKeys newKey = new PublicKeys(
                        didId + "#key-1",
                        "Ed25519VerificationKey2018",
                        didId,
                        newPublicKeyBase58);
                publicKeys.add(newKey);

                // Also update authentication if needed
                List<String> authentication = didDoc.getAuthentication();
                if (authentication == null) {
                    authentication = new ArrayList<>();
                    didDoc.setAuthentication(authentication);
                }
                if (!authentication.contains(didId + "#key-1")) {
                    authentication.add(didId + "#key-1");
                }
            } else {
                // Update existing public key
                publicKeys.get(0).setPublicKeyBase58(newPublicKeyBase58);
            }
        }

        // Update service endpoint if provided
        if (serviceEndpoint != null && !serviceEndpoint.isEmpty()) {
            List<Services> services = didDoc.getServices();
            if (services == null) {
                services = new ArrayList<>();
                didDoc.setServices(services);
            }

            // If services list is empty, create a new Services entry
            if (services.isEmpty()) {
                Services newService = new Services(
                        didId + "#credential-repository",
                        "CredentialRepositoryService",
                        serviceEndpoint);
                services.add(newService);
            } else {
                // Update existing service endpoint
                services.get(0).setServiceEndpoint(serviceEndpoint);
            }
        }

        // Get deterministic timestamp (similar to CreateDID)
        String nowTime = getNowTime(ctx);

        // Update transaction metadata (similar to CreateDID)
        String txId = ctx.getStub().getTxId();
        long blockNumber = ctx.getStub().getTxTimestamp().getEpochSecond();

        // Update DID document metadata
        didDoc.setDidUpdated(nowTime);
        didDoc.setDidVersion(incrementVersion(didDoc.getDidVersion()));
        didDoc.setBlockchainTxId(txId);
        didDoc.setBlockNumber(blockNumber);

        return putDID(ctx, didDoc);
    }

    /**
     * Get all DIDs from the ledger
     *
     * @param ctx the transaction context
     * @return JSON string of all DIDs
     */
    @Transaction(intent = Transaction.TYPE.EVALUATE)
    public String GetAllDIDs(final Context ctx) {
        ChaincodeStub stub = ctx.getStub();
        List<DIDDocument> allDIDs = new ArrayList<>();

        QueryResultsIterator<KeyValue> results = stub.getStateByRange("DID_", "DID_~");

        for (KeyValue result : results) {
            DIDDocument didDoc = genson.deserialize(result.getStringValue(), DIDDocument.class);
            allDIDs.add(didDoc);
        }

        return genson.serialize(allDIDs);
    }

    /**
     * Get all credentials from the ledger
     *
     * @param ctx the transaction context
     * @return JSON string of all credentials
     */
    @Transaction(intent = Transaction.TYPE.EVALUATE)
    public String GetAllCredentials(final Context ctx) {
        ChaincodeStub stub = ctx.getStub();
        List<VerifiableCredential> allCredentials = new ArrayList<>();

        QueryResultsIterator<KeyValue> results = stub.getStateByRange("CREDENTIAL_", "CREDENTIAL_~");

        for (KeyValue result : results) {
            VerifiableCredential credential = genson.deserialize(result.getStringValue(), VerifiableCredential.class);
            allCredentials.add(credential);
        }

        return genson.serialize(allCredentials);
    }

    /**
     * Get system statistics
     *
     * @param ctx the transaction context
     * @return system statistics
     */
    @Transaction(intent = Transaction.TYPE.EVALUATE)
    public String GetSystemStats(final Context ctx) {
        ChaincodeStub stub = ctx.getStub();

        int totalDIDs = 0;
        int activeDIDs = 0;
        int totalCredentials = 0;
        int activeCredentials = 0;
        int revokedCredentials = 0;
        long blockHeight = 0;

        // Count DIDs
        QueryResultsIterator<KeyValue> didResults = stub.getStateByRange("DID_", "DID_~");
        for (KeyValue result : didResults) {
            totalDIDs++;
            DIDDocument didDoc = genson.deserialize(result.getStringValue(), DIDDocument.class);
            if ("active".equals(didDoc.getStatus())) {
                activeDIDs++;
            }
        }

        // Count Credentials
        QueryResultsIterator<KeyValue> credResults = stub.getStateByRange("CREDENTIAL_", "CREDENTIAL_~");
        for (KeyValue result : credResults) {
            totalCredentials++;
            VerifiableCredential credential = genson.deserialize(result.getStringValue(), VerifiableCredential.class);
            if ("active".equals(credential.getStatus())) {
                activeCredentials++;
            } else if ("revoked".equals(credential.getStatus())) {
                revokedCredentials++;
            }
        }

        blockHeight = getCurrentBlockHeight(ctx.getStub());

        SystemStats stats = new SystemStats(totalDIDs, activeDIDs, totalCredentials,
                activeCredentials, revokedCredentials, blockHeight,
                getNowTime(ctx));

        return genson.serialize(stats);
    }

    /**
     * Query authentication logs by user DID
     *
     * @param ctx     the transaction context
     * @param userDID the user's DID
     * @return list of authentication logs
     */
    @Transaction(intent = Transaction.TYPE.EVALUATE)
    public String GetAuthenticationLogs(final Context ctx, final String userDID) {
        ChaincodeStub stub = ctx.getStub();
        List<AuthenticationLog> logs = new ArrayList<>();

        QueryResultsIterator<KeyValue> results = stub.getStateByRange("AUTH_LOG_", "AUTH_LOG_~");

        for (KeyValue result : results) {
            AuthenticationLog log = genson.deserialize(result.getStringValue(), AuthenticationLog.class);
            if (log.getUserDID().equals(userDID)) {
                logs.add(log);
            }
        }

        return genson.serialize(logs);
    }

    /**
     * Register Organization User
     */
    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public String RegisterOrganizationUser(Context ctx, String userJson) {
        Map<String, Object> userData = genson.deserialize(userJson, Map.class);
        String fabricUserId = (String) userData.get("fabricUserId");

        // Get current time
        String nowTime = getNowTime(ctx);

        if (userExists(ctx, fabricUserId)) {
            throw new ChaincodeException("User already exists: " + fabricUserId);
        }

        userData.put("createdAt", nowTime);
        userData.put("updatedAt", nowTime);
        userData.put("status", "ACTIVE");
        userData.put("version", 1);

        String json = genson.serialize(userData);
        ctx.getStub().putState(getUserKey(fabricUserId), json.getBytes(StandardCharsets.UTF_8));

        Map<String, Object> response = new HashMap<>();
        response.put("txId", ctx.getStub().getTxId());
        response.put("message", "User registered successfully");

        return genson.serialize(response);
    }

    /**
     * Update User Role
     */
    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public String UpdateUserRole(Context ctx, String updateJson) {
        Map<String, Object> updateData = genson.deserialize(updateJson, Map.class);
        String fabricUserId = (String) updateData.get("fabricUserId");

        // Get current time
        String nowTime = getNowTime(ctx);

        byte[] userBytes = ctx.getStub().getState(getUserKey(fabricUserId));
        if (userBytes == null || userBytes.length == 0) {
            throw new ChaincodeException("User not found: " + fabricUserId);
        }

        Map<String, Object> user = genson.deserialize(new String(userBytes), Map.class);
        user.put("roleCode", updateData.get("newRoleCode"));
        user.put("permissions", updateData.get("newPermissions"));
        user.put("updatedAt", nowTime);
        user.put("version", ((Number) user.get("version")).intValue() + 1);

        ctx.getStub().putState(getUserKey(fabricUserId),
                genson.serialize(user).getBytes(StandardCharsets.UTF_8));

        Map<String, Object> response = new HashMap<>();
        response.put("txId", ctx.getStub().getTxId());
        response.put("message", "User role updated successfully");

        return genson.serialize(response);
    }

    /**
     * Update User Permissions
     */
    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public void UpdateUserPermissions(Context ctx, String updateJson) {
        Map<String, Object> updateData = genson.deserialize(updateJson, Map.class);
        String fabricUserId = (String) updateData.get("fabricUserId");

        // Get current time
        String nowTime = getNowTime(ctx);

        byte[] userBytes = ctx.getStub().getState(getUserKey(fabricUserId));
        if (userBytes == null || userBytes.length == 0) {
            throw new ChaincodeException("User not found: " + fabricUserId);
        }

        Map<String, Object> user = genson.deserialize(new String(userBytes), Map.class);
        user.put("permissions", updateData.get("permissions"));
        user.put("updatedAt", nowTime);
        user.put("version", ((Number) user.get("version")).intValue() + 1);

        ctx.getStub().putState(getUserKey(fabricUserId),
                genson.serialize(user).getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Revoke User Access
     */
    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public String RevokeUserAccess(Context ctx, String revokeJson) {
        Map<String, Object> revokeData = genson.deserialize(revokeJson, Map.class);
        String fabricUserId = (String) revokeData.get("fabricUserId");

        // Get current time
        String nowTime = getNowTime(ctx);

        byte[] userBytes = ctx.getStub().getState(getUserKey(fabricUserId));
        if (userBytes == null || userBytes.length == 0) {
            throw new ChaincodeException("User not found: " + fabricUserId);
        }

        Map<String, Object> user = genson.deserialize(new String(userBytes), Map.class);
        user.put("status", "REVOKED");
        user.put("revokedAt", nowTime);
        user.put("revokeReason", revokeData.get("reason"));
        user.put("updatedAt", nowTime);
        user.put("version", ((Number) user.get("version")).intValue() + 1);

        ctx.getStub().putState(getUserKey(fabricUserId),
                genson.serialize(user).getBytes(StandardCharsets.UTF_8));

        Map<String, Object> response = new HashMap<>();
        response.put("txId", ctx.getStub().getTxId());
        response.put("message", "User access revoked");

        return genson.serialize(response);
    }

    /**
     * Restore User Access
     */
    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public String RestoreUserAccess(Context ctx, String restoreJson) {
        Map<String, Object> restoreData = genson.deserialize(restoreJson, Map.class);
        String fabricUserId = (String) restoreData.get("fabricUserId");

        // Get current time
        String nowTime = getNowTime(ctx);

        byte[] userBytes = ctx.getStub().getState(getUserKey(fabricUserId));
        if (userBytes == null || userBytes.length == 0) {
            throw new ChaincodeException("User not found: " + fabricUserId);
        }

        Map<String, Object> user = genson.deserialize(new String(userBytes), Map.class);
        user.put("status", "ACTIVE");
        user.put("restoredAt", nowTime);
        user.put("updatedAt", nowTime);
        user.put("version", ((Number) user.get("version")).intValue() + 1);

        ctx.getStub().putState(getUserKey(fabricUserId),
                genson.serialize(user).getBytes(StandardCharsets.UTF_8));

        Map<String, Object> response = new HashMap<>();
        response.put("txId", ctx.getStub().getTxId());
        response.put("message", "User access restored");

        return genson.serialize(response);
    }

    /**
     * Read / Query Users
     */
    @Transaction(intent = Transaction.TYPE.EVALUATE)
    public String ReadOrganizationUser(Context ctx, String fabricUserId) {
        byte[] data = ctx.getStub().getState(getUserKey(fabricUserId));
        if (data == null || data.length == 0) {
            throw new ChaincodeException("User not found: " + fabricUserId);
        }
        return new String(data, StandardCharsets.UTF_8);
    }

    @Transaction(intent = Transaction.TYPE.EVALUATE)
    public String GetAllOrganizationUsers(Context ctx) {
        QueryResultsIterator<KeyValue> results = ctx.getStub().getStateByRange("USER_", "USER_z");
        List<Map<String, Object>> users = new ArrayList<>();
        for (KeyValue kv : results) {
            Map<String, Object> user = genson.deserialize(kv.getStringValue(), Map.class);
            users.add(user);
        }
        return genson.serialize(users);
    }

    /**
     * Serialize DID document in canonical (deterministic) JSON format
     * This ensures consistent byte-level output across all endorsing peers
     * to prevent endorsement mismatches in multi-organization Fabric networks
     * 
     * @param didDoc the DID document to serialize
     * @return canonical JSON string with sorted fields
     */
    private String canonicalSerializeDID(final DIDDocument didDoc) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            // Enable deterministic serialization by ordering map entries
            mapper.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, true);
            // Sort properties in output
            mapper.configure(SerializationFeature.INDENT_OUTPUT, false);
            return mapper.writeValueAsString(didDoc);
        } catch (JsonProcessingException e) {
            // Fallback to Genson if Jackson fails
            return genson.serialize(didDoc);
        }
    }

    /**
     * Store DID document on the ledger with canonical serialization
     * Ensures all endorsing peers produce byte-identical responses
     */
    private DIDDocument putDID(final Context ctx, final DIDDocument didDoc) {
        String canonicalJson = canonicalSerializeDID(didDoc);
        ctx.getStub().putStringState("DID_" + didDoc.getId(), canonicalJson);
        return didDoc;
    }

    /**
     * Store verifiable credential on the ledger
     */
    private VerifiableCredential putCredential(final Context ctx, final VerifiableCredential credential) {
        String sortedJson = genson.serialize(credential);
        ctx.getStub().putStringState("CREDENTIAL_" + credential.getId(), sortedJson);
        return credential;
    }

    /**
     * Log authentication attempt
     */
    private void logAuthentication(final Context ctx, final String userDID, final String verifierDID,
            final String authType, final String result, final String reason) {
        // Use transaction timestamp for determinism
        Instant txTime = ctx.getStub().getTxTimestamp();
        String logId = "auth_log_" + txTime.toEpochMilli() + "_" + userDID.hashCode();

        AuthenticationLog log = new AuthenticationLog();
        log.setId(logId);
        log.setTimestamp(getNowTime(ctx));
        log.setUserDID(userDID);
        log.setVerifierDID(verifierDID);
        log.setAuthType(authType);
        log.setResult(result);
        log.setChallengeHash(generateHash(userDID + verifierDID + txTime.toEpochMilli()));

        String logJson = genson.serialize(log);
        ctx.getStub().putStringState("AUTH_LOG_" + logId, logJson);
    }

    /**
     * Generate SHA-256 hash
     */
    private String generateHash(final String data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data.getBytes("UTF-8"));
            StringBuilder hexString = new StringBuilder();

            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }

            return hexString.toString();
        } catch (Exception e) {
            throw new ChaincodeException("Error generating hash", SLUDIErrors.INVALID_DATA.toString());
        }
    }

    /**
     * Increment version number
     */
    private String incrementVersion(final String currentVersion) {
        try {
            String[] parts = currentVersion.split("\\.");
            int major = Integer.parseInt(parts[0]);
            int minor = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;

            minor++;
            return major + "." + minor;
        } catch (Exception e) {
            return "1.0";
        }
    }

    /**
     * Get the current time in ISO 8601 format
     *
     * @param ctx the transaction context
     * @return current time as a string
     */
    private String getNowTime(final Context ctx) {
        Instant currentTime = ctx.getStub().getTxTimestamp();
        Timestamp txTimestamp = Timestamp.newBuilder()
                .setSeconds(currentTime.getEpochSecond())
                .setNanos(currentTime.getNano())
                .build();
        String nowTime = LocalDateTime
                .ofInstant(Instant.ofEpochSecond(txTimestamp.getSeconds(), txTimestamp.getNanos()),
                        ZoneId.of("Asia/Colombo"))
                .toString();

        return nowTime;
    }

    /**
     * Get expiration date
     *
     * @param startDate  the start date in ISO 8601 format
     * @param yearsToAdd number of years to add
     * @return the expiration date in ISO 8601 format
     */
    private String getExpirationDate(final String startDate, final int yearsToAdd) {
        LocalDateTime dateTime = LocalDateTime.parse(startDate);
        dateTime = dateTime.plusYears(yearsToAdd);
        return dateTime.toString();
    }

    /**
     * Get the current block height
     *
     * @param stub the chaincode stub
     * @return the current block height
     */
    private long getBlockHeight(ChaincodeStub stub) {
        String key = "\u0000BLOCK_HEIGHT\u0000";
        String blockHeightStr = stub.getStringState(key);
        long blockHeight;

        if (blockHeightStr == null || blockHeightStr.isEmpty()) {
            blockHeight = 0L; // initial value
        } else {
            blockHeight = Long.parseLong(blockHeightStr);
        }

        // Increment and store back
        long newHeight = blockHeight + 1;
        stub.putStringState(key, String.valueOf(newHeight));

        return blockHeight; // return current height before increment
    }

    private long getCurrentBlockHeight(ChaincodeStub stub) {
        String blockHeightStr = stub.getStringState("\u0000BLOCK_HEIGHT\u0000");
        if (blockHeightStr == null || blockHeightStr.isEmpty()) {
            return 0L; // no blocks yet
        }
        return Long.parseLong(blockHeightStr);
    }

    private String getUserKey(String fabricUserId) {
        return "USER_" + fabricUserId;
    }

    private boolean userExists(Context ctx, String fabricUserId) {
        byte[] data = ctx.getStub().getState(getUserKey(fabricUserId));
        return data != null && data.length > 0;
    }

}
