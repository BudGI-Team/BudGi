package com.app.data.repository

import com.app.data.local.SpaceJsonCodec
import com.app.data.local.dao.SpaceDao
import com.app.data.local.dao.UserDao
import com.app.data.local.entity.SharedSpaceEntity
import com.app.data.remote.api.AddGoalRequest
import com.app.data.remote.api.CreateSpaceRequest
import com.app.data.remote.api.SpaceApiService
import com.app.data.remote.api.SpaceDto
import com.app.domain.repository.SpaceRepository
import kotlinx.coroutines.flow.Flow
import java.io.IOException
import java.net.ConnectException
import java.net.UnknownHostException
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject

class SpaceRepositoryImpl @Inject constructor(
    private val spaceApi: SpaceApiService,
    private val spaceDao: SpaceDao,
    private val userDao: UserDao,
    @Suppress("UNUSED_PARAMETER") private val gson: com.google.gson.Gson
) : SpaceRepository {

    override fun observeSpaces(): Flow<List<SharedSpaceEntity>> = spaceDao.observeSpaces()

    override fun observeSpaceById(id: String): Flow<SharedSpaceEntity?> = spaceDao.observeSpaceById(id)

    override suspend fun getSpaceById(id: String): SharedSpaceEntity? = spaceDao.getSpaceById(id)

    private fun isNetworkError(throwable: Throwable): Boolean {
        return throwable is IOException || throwable is ConnectException || throwable is UnknownHostException
    }

    override suspend fun refreshSpaces(): Result<Unit> = runCatching {
        try {
            val response = spaceApi.getSpaces()
            val spacesList = response.data?.spaces
            if (response.success && spacesList != null) {
                val currentSpaces = spaceDao.getAllSpacesDirect()
                val pendingSpaces = currentSpaces.filter { it.syncStatus != "SYNCED" }
                val existingById = currentSpaces.associateBy { it.id }

                val serverEntities = spacesList.map { dto ->
                    val base = dto.toEntity()
                    val localMatch = pendingSpaces.find { it.id == base.id }
                    if (localMatch != null) {
                        localMatch
                    } else {
                        // Preserve locally tracked split expenses if server doesn't store them yet
                        val existingExpenses = existingById[base.id]?.expensesJson
                        if (!existingExpenses.isNullOrBlank()) base.copy(expensesJson = existingExpenses) else base
                    }
                }

                if (serverEntities.isNotEmpty()) {
                    spaceDao.insertSpaces(serverEntities)
                }

                // Re-keep local pending creations/joins that aren't on server yet
                val pendingCreates = pendingSpaces.filter {
                    it.syncStatus == "PENDING_CREATE" || it.syncStatus == "PENDING_JOIN"
                }
                if (pendingCreates.isNotEmpty()) {
                    spaceDao.insertSpaces(pendingCreates)
                }
            }
        } catch (_: Throwable) {
            // Graceful offline fallback: keep cached spaces intact without crashing UI
        }
    }

    override suspend fun createSpace(name: String, type: String): Result<SharedSpaceEntity> = runCatching {
        val tempId = "space_${UUID.randomUUID().toString().take(12)}"
        val randomInviteCode = (1..6).map { "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".random() }.joinToString("")
        val currentMember = getCurrentUserDtoMap()
        val localEntity = SharedSpaceEntity(
            id = tempId,
            name = name,
            type = type,
            inviteCode = randomInviteCode,
            membersJson = SpaceJsonCodec.encodeList(listOf(currentMember)),
            goalsJson = "[]",
            expensesJson = "[]",
            syncStatus = "PENDING_CREATE"
        )
        spaceDao.insertSpace(localEntity)

        try {
            val response = spaceApi.createSpace(CreateSpaceRequest(name, type))
            val serverSpace = response.data?.space
            if (response.success && serverSpace != null) {
                val serverEntity = serverSpace.toEntity().copy(
                    expensesJson = localEntity.expensesJson
                )
                spaceDao.deleteSpace(tempId)
                spaceDao.insertSpace(serverEntity)
                serverEntity
            } else {
                localEntity
            }
        } catch (_: Throwable) {
            localEntity
        }
    }

    private suspend fun getCurrentUserDtoMap(): Map<String, Any> {
        val userEntity = userDao.getLoggedInUserSync()
        val nameParts = (userEntity?.name ?: "You").split(" ", limit = 2)
        val firstName = nameParts.getOrNull(0) ?: "You"
        val lastName = nameParts.getOrNull(1) ?: ""

        val userIdMap = mapOf(
            "_id" to (userEntity?.uid ?: "current_user"),
            "firstName" to firstName,
            "lastName" to lastName,
            "email" to (userEntity?.email ?: ""),
            "profileImage" to (userEntity?.profileImage ?: "")
        )
        return mapOf(
            "userId" to userIdMap,
            "role" to "OWNER",
            "joinedAt" to Instant.now().toString()
        )
    }

    override suspend fun joinSpace(inviteCode: String): Result<SharedSpaceEntity> = runCatching {
        val cleanCode = inviteCode.trim().uppercase()
        try {
            val response = spaceApi.joinSpace(cleanCode)
            val serverSpace = response.data?.space
            if (response.success && serverSpace != null) {
                val entity = serverSpace.toEntity()
                spaceDao.insertSpace(entity)
                entity
            } else {
                throw Exception(response.message ?: "Failed to join space")
            }
        } catch (e: Throwable) {
            if (!isNetworkError(e) && e.message?.contains("Invalid", ignoreCase = true) == true) {
                throw e
            }
            val tempId = "temp_join_${UUID.randomUUID().toString().take(8)}"
            val currentMember = getCurrentUserDtoMap()
            val entity = SharedSpaceEntity(
                id = tempId,
                name = "Vault ($cleanCode)",
                type = "CUSTOM",
                inviteCode = cleanCode,
                membersJson = SpaceJsonCodec.encodeList(listOf(currentMember)),
                goalsJson = "[]",
                expensesJson = "[]",
                syncStatus = "PENDING_JOIN"
            )
            spaceDao.insertSpace(entity)
            entity
        }
    }

    override suspend fun addGoal(
        spaceId: String,
        title: String,
        targetAmount: Double,
        category: String
    ): Result<SharedSpaceEntity> = runCatching {
        val localSpace = spaceDao.getSpaceById(spaceId) ?: throw Exception("Space not found")
        // Optimistic local save so offline or draft spaces work instantaneously
        val goals = SpaceJsonCodec.parseList(localSpace.goalsJson).toMutableList()
        val newGoal = mapOf<String, Any>(
            "_id" to "temp_goal_${UUID.randomUUID()}",
            "title" to title,
            "targetAmount" to targetAmount,
            "currentAmount" to 0.0,
            "category" to category,
            "isPending" to true
        )
        goals.add(newGoal)
        val optimistic = localSpace.copy(
            goalsJson = SpaceJsonCodec.encodeList(goals),
            syncStatus = if (localSpace.syncStatus == "SYNCED") "PENDING_UPDATE" else localSpace.syncStatus
        )
        spaceDao.insertSpace(optimistic)

        if (localSpace.syncStatus == "SYNCED" && !spaceId.startsWith("space_") && !spaceId.startsWith("temp_")) {
            try {
                val response = spaceApi.addGoal(spaceId, AddGoalRequest(title, targetAmount, category))
                val serverSpace = response.data?.space
                if (response.success && serverSpace != null) {
                    val entity = serverSpace.toEntity().copy(expensesJson = localSpace.expensesJson)
                    spaceDao.insertSpace(entity)
                    return@runCatching entity
                }
            } catch (_: Throwable) {
                // Keep optimistic pending goal
            }
        }
        optimistic
    }

    override suspend fun contributeToGoal(
        spaceId: String,
        goalTitle: String,
        amount: Double
    ): Result<SharedSpaceEntity> = runCatching {
        val localSpace = spaceDao.getSpaceById(spaceId) ?: throw Exception("Space not found")
        val goals = SpaceJsonCodec.parseList(localSpace.goalsJson)
        val updatedGoals = goals.map { goal ->
            val title = goal["title"] as? String ?: ""
            val id = goal["_id"] as? String ?: ""
            if (title.equals(goalTitle, ignoreCase = true) || id == goalTitle) {
                val cur = (goal["currentAmount"] as? Number)?.toDouble() ?: 0.0
                val target = (goal["targetAmount"] as? Number)?.toDouble() ?: 0.0
                val newAmt = (cur + amount).coerceAtMost((target * 2).coerceAtLeast(cur + amount))
                goal.toMutableMap().apply {
                    put("currentAmount", newAmt)
                    put("isPending", true)
                }
            } else {
                goal
            }
        }
        val updated = localSpace.copy(
            goalsJson = SpaceJsonCodec.encodeList(updatedGoals),
            syncStatus = if (localSpace.syncStatus == "SYNCED") "PENDING_UPDATE" else localSpace.syncStatus
        )
        spaceDao.insertSpace(updated)
        updated
    }

    override suspend fun deleteGoal(
        spaceId: String,
        goalTitle: String
    ): Result<SharedSpaceEntity> = runCatching {
        val localSpace = spaceDao.getSpaceById(spaceId) ?: throw Exception("Space not found")
        val goals = SpaceJsonCodec.parseList(localSpace.goalsJson)
        val updatedGoals = goals.filterNot {
            val title = it["title"] as? String ?: ""
            val id = it["_id"] as? String ?: ""
            title.equals(goalTitle, ignoreCase = true) || id == goalTitle
        }
        val updated = localSpace.copy(
            goalsJson = SpaceJsonCodec.encodeList(updatedGoals),
            syncStatus = if (localSpace.syncStatus == "SYNCED") "PENDING_UPDATE" else localSpace.syncStatus
        )
        spaceDao.insertSpace(updated)
        updated
    }

    override suspend fun addExpense(
        spaceId: String,
        description: String,
        amount: Double,
        paidById: String,
        paidByName: String,
        splitWithMemberIds: List<String>,
        category: String
    ): Result<SharedSpaceEntity> = runCatching {
        val localSpace = spaceDao.getSpaceById(spaceId) ?: throw Exception("Space not found")
        val expenses = SpaceJsonCodec.parseList(localSpace.expensesJson).toMutableList()
        val newExpense = mapOf<String, Any>(
            "id" to "exp_${UUID.randomUUID().toString().take(10)}",
            "description" to description,
            "amount" to amount,
            "paidById" to paidById,
            "paidByName" to paidByName,
            "splitWithMemberIds" to splitWithMemberIds,
            "category" to category,
            "date" to LocalDate.now().toString(),
            "timestamp" to System.currentTimeMillis(),
            "isSettlement" to false
        )
        expenses.add(0, newExpense)
        val updated = localSpace.copy(expensesJson = SpaceJsonCodec.encodeList(expenses))
        spaceDao.insertSpace(updated)
        updated
    }

    override suspend fun settleUp(
        spaceId: String,
        fromMemberId: String,
        fromMemberName: String,
        toMemberId: String,
        toMemberName: String,
        amount: Double
    ): Result<SharedSpaceEntity> = runCatching {
        val localSpace = spaceDao.getSpaceById(spaceId) ?: throw Exception("Space not found")
        val expenses = SpaceJsonCodec.parseList(localSpace.expensesJson).toMutableList()
        val newExpense = mapOf<String, Any>(
            "id" to "settle_${UUID.randomUUID().toString().take(10)}",
            "description" to "$fromMemberName paid $toMemberName",
            "amount" to amount,
            "paidById" to fromMemberId,
            "paidByName" to fromMemberName,
            "splitWithMemberIds" to listOf(toMemberId),
            "category" to "Settlement",
            "date" to LocalDate.now().toString(),
            "timestamp" to System.currentTimeMillis(),
            "isSettlement" to true
        )
        expenses.add(0, newExpense)
        val updated = localSpace.copy(expensesJson = SpaceJsonCodec.encodeList(expenses))
        spaceDao.insertSpace(updated)
        updated
    }

    override suspend fun deleteExpense(
        spaceId: String,
        expenseId: String
    ): Result<SharedSpaceEntity> = runCatching {
        val localSpace = spaceDao.getSpaceById(spaceId) ?: throw Exception("Space not found")
        val expenses = SpaceJsonCodec.parseList(localSpace.expensesJson)
        val updatedExpenses = expenses.filterNot { it["id"] == expenseId }
        val updated = localSpace.copy(expensesJson = SpaceJsonCodec.encodeList(updatedExpenses))
        spaceDao.insertSpace(updated)
        updated
    }

    override suspend fun deleteSpace(spaceId: String): Result<Unit> = runCatching {
        spaceDao.deleteSpace(spaceId)
    }

    override suspend fun syncPendingSpaces(): Result<Unit> = runCatching {
        val localSpaces = spaceDao.getAllSpacesDirect()
        for (space in localSpaces) {
            when (space.syncStatus) {
                "PENDING_CREATE" -> {
                    try {
                        val response = spaceApi.createSpace(CreateSpaceRequest(space.name, space.type))
                        val sSpace = response.data?.space
                        if (response.success && sSpace != null) {
                            spaceDao.deleteSpace(space.id)
                            var finalEntity = sSpace.toEntity().copy(expensesJson = space.expensesJson)
                            for (goal in getPendingGoals(space.goalsJson)) {
                                val title = goal["title"] as? String ?: continue
                                val target = (goal["targetAmount"] as? Number)?.toDouble() ?: continue
                                val category = goal["category"] as? String ?: "Savings"
                                try {
                                    val goalResp = spaceApi.addGoal(
                                        finalEntity.id,
                                        AddGoalRequest(title, target, category)
                                    )
                                    val gSpace = goalResp.data?.space
                                    if (goalResp.success && gSpace != null) {
                                        finalEntity = gSpace.toEntity().copy(expensesJson = space.expensesJson)
                                    }
                                } catch (_: Throwable) {}
                            }
                            spaceDao.insertSpace(finalEntity)
                        }
                    } catch (_: Throwable) {}
                }
                "PENDING_JOIN" -> {
                    try {
                        val response = spaceApi.joinSpace(space.inviteCode)
                        val sSpace = response.data?.space
                        if (response.success && sSpace != null) {
                            spaceDao.deleteSpace(space.id)
                            spaceDao.insertSpace(sSpace.toEntity().copy(expensesJson = space.expensesJson))
                        }
                    } catch (_: Throwable) {}
                }
                "PENDING_UPDATE" -> {
                    try {
                        var finalEntity = space
                        for (goal in getPendingGoals(space.goalsJson)) {
                            val title = goal["title"] as? String ?: continue
                            val target = (goal["targetAmount"] as? Number)?.toDouble() ?: continue
                            val category = goal["category"] as? String ?: "Savings"
                            try {
                                val goalResp = spaceApi.addGoal(
                                    space.id,
                                    AddGoalRequest(title, target, category)
                                )
                                val gSpace = goalResp.data?.space
                                if (goalResp.success && gSpace != null) {
                                    finalEntity = gSpace.toEntity().copy(expensesJson = space.expensesJson)
                                }
                            } catch (_: Throwable) {}
                        }
                        spaceDao.insertSpace(finalEntity.copy(syncStatus = "SYNCED"))
                    } catch (_: Throwable) {}
                }
            }
        }
        refreshSpaces()
    }

    private fun getPendingGoals(goalsJson: String): List<Map<String, Any>> {
        return SpaceJsonCodec.parseList(goalsJson).filter { it["isPending"] == true }
    }

    private fun SpaceDto.toEntity(): SharedSpaceEntity {
        val resolvedId = id?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
        val fallbackInvite = (1..6).map { "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".random() }.joinToString("")
        val memberMaps = (members ?: emptyList()).map { m ->
            val userMap = m.userId?.let { u ->
                mapOf<String, Any?>(
                    "_id" to (u._id ?: ""),
                    "firstName" to (u.firstName ?: ""),
                    "lastName" to (u.lastName ?: ""),
                    "email" to (u.email ?: ""),
                    "profileImage" to (u.profileImage ?: "")
                )
            }
            mapOf<String, Any?>(
                "userId" to userMap,
                "role" to (m.role ?: "MEMBER"),
                "joinedAt" to (m.joinedAt ?: "")
            )
        }
        val goalMaps = (goals ?: emptyList()).map { g ->
            mapOf<String, Any?>(
                "_id" to (g._id ?: ""),
                "title" to (g.title ?: "Goal"),
                "targetAmount" to (g.targetAmount ?: 0.0),
                "currentAmount" to (g.currentAmount ?: 0.0),
                "category" to (g.category ?: "Savings")
            )
        }
        return SharedSpaceEntity(
            id = resolvedId,
            name = name?.takeIf { it.isNotBlank() } ?: "Shared Space",
            type = type?.takeIf { it.isNotBlank() } ?: "CUSTOM",
            inviteCode = if (!inviteCode.isNullOrBlank()) inviteCode else fallbackInvite,
            membersJson = SpaceJsonCodec.encodeList(memberMaps),
            goalsJson = SpaceJsonCodec.encodeList(goalMaps),
            expensesJson = "[]",
            syncStatus = "SYNCED"
        )
    }
}
