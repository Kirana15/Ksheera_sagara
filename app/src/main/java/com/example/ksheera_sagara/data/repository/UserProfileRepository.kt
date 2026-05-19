package com.example.ksheera_sagara.data.repository

import com.example.ksheera_sagara.data.local.dao.UserProfileDao
import com.example.ksheera_sagara.data.local.entity.UserProfileEntity


class UserProfileRepository(
    private val dao: UserProfileDao
) {
    fun observeProfile() = dao.observeProfile()

    suspend fun ensureDefaultProfile() {
        if (dao.profileCount() == 0) {
            dao.upsertProfile(
                UserProfileEntity(
                    userName = "Kirana",
                    email = "kiranaish15@gmail.com",
                    phone = "+91 9900887766",
                    profileImageUri = null
                )
            )
        }
    }

    suspend fun updateUserName(name: String) {
        dao.updateUserName(name)
    }

    suspend fun updateProfileImage(uri: String?) {
        dao.updateProfileImage(uri)
    }
    suspend fun upsertProfile(profile: UserProfileEntity) {
        dao.upsertProfile(profile)
    }

}