package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface VaultDao {

    // Identity Methods
    @Query("SELECT * FROM identity_table WHERE id = 1 LIMIT 1")
    fun getIdentity(): Flow<IdentityEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIdentity(identity: IdentityEntity)

    @Query("DELETE FROM identity_table WHERE id = 1")
    suspend fun deleteIdentity()

    // Credentials Methods
    @Query("SELECT * FROM credentials_table ORDER BY id DESC")
    fun getCredentials(): Flow<List<CredentialEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCredential(credential: CredentialEntity)

    @Query("DELETE FROM credentials_table WHERE id = :id")
    suspend fun deleteCredentialById(id: Int)

    // Connected Services Methods
    @Query("SELECT * FROM connected_services_table ORDER BY connectedDate DESC")
    fun getConnectedServices(): Flow<List<ConnectedServiceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConnectedService(service: ConnectedServiceEntity)

    @Query("DELETE FROM connected_services_table WHERE id = :id")
    suspend fun deleteConnectedServiceById(id: Int)

    // Signing Logs Methods
    @Query("SELECT * FROM signing_logs_table ORDER BY timestamp DESC")
    fun getSigningLogs(): Flow<List<SigningLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSigningLog(log: SigningLogEntity)

    @Query("DELETE FROM signing_logs_table")
    suspend fun clearSigningLogs()

    // Documents Methods
    @Query("SELECT * FROM documents_table ORDER BY uploadDate DESC")
    fun getDocuments(): Flow<List<DocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(document: DocumentEntity)

    @Update
    suspend fun updateDocument(document: DocumentEntity)

    @Query("DELETE FROM documents_table WHERE id = :id")
    suspend fun deleteDocumentById(id: Int)
}
