/*
 * SPDX-License-Identifier: Apache-2.0
 */
package org.example.contract;

import com.google.protobuf.Timestamp;

import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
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

@Contract(
        name = "sludi",
        info = @Info(
                title = "SLUDI Digital Identity System",
                description = "Sri Lankan Universal Digital Identity Management System",
                version = "1.0.0",
                license = @License(
                        name = "Apache 2.0 License",
                        url = "http://www.apache.org/licenses/LICENSE-2.0.html"),
                contact = @Contact(
                        email = "info@sludi.gov.lk",
                        name = "SLUDI Development Team",
                        url = "https://sludi.gov.lk")))
@Default
public final class SLUDIContract implements ContractInterface {

    private final Genson genson = new Genson();

    private enum SLUDIErrors {
        DID_NOT_FOUND,
        DID_ALREADY_EXISTS,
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
                "eyJhbGciOiJFZERTQSIsImI2NCI6ZmFsc2UsImNyaXQiOlsiYjY0Il19...");

        DIDDocument govDID = new DIDDocument("did:sludi:government789",
                initialDIDVersion,
                timestamp,  // Use fixed timestamp
                timestamp,  // Use fixed timestamp
                govPublicKeys,
                govAuth,
                govServices,
                "active",
                govProof,
                "tx1234567890",  // Example transaction ID
                1L);  // Example block number

        putDID(ctx, govDID);
    }

    /**
     * Register a new citizen with DID creation
     *
     * @param ctx the transaction context
     * @param nic the NIC number of citizen
     */
    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public DIDDocument CreateDID(
            final Context ctx,
            final String nic,
            final String signatureValue) {

        // Get current time in ISO 8601 format
        String nowTime = getNowTime(ctx);

        // Get transaction ID and block number
        String txId = ctx.getStub().getTxId();
        long blockNumber = getBlockHeight(ctx.getStub());

        String didId = "did:sludi:" + nic;

        if (DIDExists(ctx, didId)) {
            String errorMessage = String.format("DID %s already exists", didId);
            System.out.println(errorMessage);
            throw new ChaincodeException(errorMessage, SLUDIErrors.DID_ALREADY_EXISTS.toString());
        }

        // Validate NIC format (basic validation)
        if (nic == null || nic.length() != 12) {
            throw new ChaincodeException("Invalid NIC format", SLUDIErrors.INVALID_DATA.toString());
        }

        // Create authentication
        List<String> authentication = new ArrayList<>();
        authentication.add(didId + "#key-1");

        // Create services
        List<Services> services = new ArrayList<>();
        services.add(new Services(didId + "#credential-repository",
                "CredentialRepositoryService",
                "https://sludi.gov.lk/credentials"));

        // Get issuer info from Fabric identity
        String issuerMSP = ctx.getClientIdentity().getMSPID();
        String issuerDID = "did:sludi:" + issuerMSP.toLowerCase();

        // Create proof
        ProofData proof = new ProofData(
                PROOF_TYPE,
                nowTime,
                issuerDID + "#key-1",
                signatureValue
        );

        DIDDocument didDoc = new DIDDocument(didId,
                initialDIDVersion,
                nowTime,
                nowTime,
                authentication,
                services,
                "active",
                proof,
                txId,
                blockNumber);

        return putDID(ctx, didDoc);
    }

    /**
     * Issue a verifiable credential
     *
     * @param ctx the transaction context
     * @param subjectDID DID of the credential subject
     * @param credentialType type of credential (NIC, Passport, etc.)
     * @param supportingDocuments List of hash values supportingDocuments
     * @param credentialSubjectHash hash value of credentialSubject
     * @param signatureValue signature of issued Org
     * @return the issued verifiable credential
     */
    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public VerifiableCredential IssueCredential(
            final Context ctx,
            final String subjectDID,
            final String credentialType,
            final List<SupportingDocument> supportingDocuments,
            final String credentialSubjectHash,
            final String signatureValue) {

        // Create a unique credential ID
        String credentialId = "credential:" + credentialType + ":" + subjectDID;

        // Verify that the subject DID exist
        if (!DIDExists(ctx, subjectDID)) {
            throw new ChaincodeException("Subject DID does not exist", SLUDIErrors.DID_NOT_FOUND.toString());
        }

        // Create context
        List<String> context = new ArrayList<>();
        context.add("https://www.w3.org/2018/credentials/v1");
        context.add("https://sludi.gov.lk/contexts/identity/v1");

        // Create type
        List<String> type = new ArrayList<>();
        type.add(credentialType);

        // Get current time
        String nowTime = getNowTime(ctx);

        // Get issuer info from Fabric identity
        String issuerMSP = ctx.getClientIdentity().getMSPID();
        String issuerDID = "did:sludi:" + issuerMSP.toLowerCase();

        // Create proof
        ProofData proof = new ProofData(
                PROOF_TYPE,
                nowTime,
                issuerDID + "#key-1",
                signatureValue
        );

        // Get transaction ID and block number
        String txId = ctx.getStub().getTxId();
        long blockNumber = getBlockHeight(ctx.getStub());

        // Expiration date (25 years from now)
        String expirationDate = getExpirationDate(nowTime, 25);

        // Create credential
        VerifiableCredential credential = new VerifiableCredential(
                context,
                credentialId,
                type,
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
                blockNumber
        );

        if (supportingDocuments != null) {
            credential.setSupportingDocuments(supportingDocuments);
        }

        return putCredential(ctx, credential);
    }

    /**
     * Read a DID document from the ledger
     *
     * @param ctx the transaction context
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
     * @param ctx the transaction context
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
                    SLUDIErrors.DESERIALIZATION_ERROR.toString()
            );
        }

        // Check credential status
        if (!"active".equals(credential.getStatus())) {
            throw new ChaincodeException(
                    String.format("Credential %s is not active. Current status: %s", credentialId, credential.getStatus()),
                    SLUDIErrors.INVALID_CREDENTIAL_STATUS.toString()
            );
        }

        // Verify issuer information exists
        if (credential.getIssuer() == null || credential.getIssuer().trim().isEmpty()) {
            throw new ChaincodeException(
                    String.format("Credential %s has invalid issuer information", credentialId),
                    SLUDIErrors.INVALID_CREDENTIAL_DATA.toString()
            );
        }

        return credential;
    }

    /**
     * Get all credentials for a specific DID
     *
     * @param ctx the transaction context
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
                VerifiableCredential credential = genson.deserialize(result.getStringValue(), VerifiableCredential.class);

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
     * @param ctx the transaction context
     * @param credentialId the credential identifier
     * @param reason reason for revocation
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
        long blockNumber = getBlockHeight(ctx.getStub());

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
     * @param ctx the transaction context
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
     * @param ctx the transaction context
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
     * @param ctx the transaction context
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
        didDoc.setDidUpdated(Instant.now().toString());

        putDID(ctx, didDoc);

        return "DID deactivated successfully";
    }

    /**
     * Update DID document (for key rotation, service updates, etc.)
     *
     * @param ctx the transaction context
     * @param didId the DID identifier
     * @param newPublicKeyBase58 new public key
     * @param serviceEndpoint new service endpoint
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

            if (!publicKeys.isEmpty()) {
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
            if (!services.isEmpty()) {
                services.get(0).setServiceEndpoint(serviceEndpoint);
            }
        }

        String nowTime = getNowTime(ctx);

        didDoc.setDidUpdated(nowTime);
        didDoc.setDidVersion(incrementVersion(didDoc.getDidVersion()));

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

        SystemStats stats = new SystemStats(totalDIDs, activeDIDs, totalCredentials,
                activeCredentials, revokedCredentials,
                Instant.now().toString());

        return genson.serialize(stats);
    }

    /**
     * Query authentication logs by user DID
     *
     * @param ctx the transaction context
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
     * Store DID document on the ledger
     */
    private DIDDocument putDID(final Context ctx, final DIDDocument didDoc) {
        String sortedJson = genson.serialize(didDoc);
        ctx.getStub().putStringState("DID_" + didDoc.getId(), sortedJson);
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
        String logId = "auth_log_" + System.currentTimeMillis() + "_" + userDID.hashCode();

        AuthenticationLog log = new AuthenticationLog();
        log.setId(logId);
        log.setTimestamp(Instant.now().toString());
        log.setUserDID(userDID);
        log.setVerifierDID(verifierDID);
        log.setAuthType(authType);
        log.setResult(result);
        log.setChallengeHash(generateHash(userDID + verifierDID + System.currentTimeMillis()));

        String logJson = genson.serialize(log);
        ctx.getStub().putStringState("AUTH_LOG_" + logId, logJson);
    }

    /**
     * Generate Ed25519 signature
     */
    private String generateSignature(String data, PrivateKey privateKey) {
        try {
            Signature signature = Signature.getInstance(SIGNATURE_ALGORITHM);
            signature.initSign(privateKey);
            signature.update(data.getBytes(StandardCharsets.UTF_8));

            byte[] signatureBytes = signature.sign();
            return Base64.getEncoder().encodeToString(signatureBytes);
        } catch (Exception e) {
            throw new RuntimeException("Error generating Ed25519 signature", e);
        }
    }

    /**
     * Verify Ed25519 signature
     */
    public boolean verifySignature(String data, String signatureValue, PublicKey publicKey) {
        try {
            Signature signature = Signature.getInstance(SIGNATURE_ALGORITHM);
            signature.initVerify(publicKey);
            signature.update(data.getBytes(StandardCharsets.UTF_8));

            byte[] signatureBytes = Base64.getDecoder().decode(signatureValue);
            return signature.verify(signatureBytes);
        } catch (Exception e) {
            return false;
        }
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
        String nowTime = LocalDateTime.ofInstant(Instant.ofEpochSecond(txTimestamp.getSeconds(), txTimestamp.getNanos()),
                ZoneId.of("Asia/Colombo")).toString();

        return nowTime;
    }

    /**
     * Get expiration date
     *
     * @param startDate the start date in ISO 8601 format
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
        String blockHeightStr = stub.getStringState("\u0000BLOCK_HEIGHT\u0000");
        if (blockHeightStr == null || blockHeightStr.isEmpty()) {
            // Initialize the block height if it doesn't exist
            long initialHeight = 0L;
            stub.putStringState("\u0000BLOCK_HEIGHT\u0000", String.valueOf(initialHeight));
            return initialHeight;
        }
        return Long.parseLong(blockHeightStr);
    }
}
