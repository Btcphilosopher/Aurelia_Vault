package com.example.data

import kotlinx.coroutines.flow.Flow

class VaultRepository(private val vaultDao: VaultDao) {

    val identity: Flow<IdentityEntity?> = vaultDao.getIdentity()
    val credentials: Flow<List<CredentialEntity>> = vaultDao.getCredentials()
    val connectedServices: Flow<List<ConnectedServiceEntity>> = vaultDao.getConnectedServices()
    val signingLogs: Flow<List<SigningLogEntity>> = vaultDao.getSigningLogs()
    val documents: Flow<List<DocumentEntity>> = vaultDao.getDocuments()

    suspend fun saveIdentity(identity: IdentityEntity) {
        vaultDao.insertIdentity(identity)
    }

    suspend fun deleteIdentity() {
        vaultDao.deleteIdentity()
    }

    suspend fun addCredential(credential: CredentialEntity) {
        vaultDao.insertCredential(credential)
    }

    suspend fun deleteCredential(id: Int) {
        vaultDao.deleteCredentialById(id)
    }

    suspend fun addConnectedService(service: ConnectedServiceEntity) {
        vaultDao.insertConnectedService(service)
    }

    suspend fun deleteConnectedService(id: Int) {
        vaultDao.deleteConnectedServiceById(id)
    }

    suspend fun logSigning(log: SigningLogEntity) {
        vaultDao.insertSigningLog(log)
    }

    suspend fun clearLogs() {
        vaultDao.clearSigningLogs()
    }

    suspend fun addDocument(document: DocumentEntity) {
        vaultDao.insertDocument(document)
    }

    suspend fun updateDocument(document: DocumentEntity) {
        vaultDao.updateDocument(document)
    }

    suspend fun deleteDocument(id: Int) {
        vaultDao.deleteDocumentById(id)
    }
}
