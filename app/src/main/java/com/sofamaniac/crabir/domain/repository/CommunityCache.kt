package com.sofamaniac.crabir.domain.repository

import android.util.Log
import com.sofamaniac.crabir.data.local.dao.CommunityDao
import com.sofamaniac.crabir.domain.model.CommunityData
import com.sofamaniac.crabir.domain.model.Fullname
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

abstract class CommunityCache<T : CommunityData>(val dao: CommunityDao<T>) : Cache<T> {
    override suspend fun insert(thing: T) = withContext(Dispatchers.IO) {
        dao.insert(thing)
    }

    override suspend fun insert(things: List<T>) = withContext(Dispatchers.IO) {
        Log.d("CommunityCache", "insert into ${this.javaClass}")
        for (thing in things) {
            dao.insert(thing)
        }
    }

    override suspend fun update(thing: T) = withContext(Dispatchers.IO) {
        dao.upsert(thing)
    }

    override suspend fun getAsync(name: Fullname): T? = withContext(Dispatchers.IO) {
        dao.getAsync(name)
    }

    override suspend fun delete(name: Fullname) = withContext(Dispatchers.IO) {
        dao.delete(name)
    }

    suspend fun getBySlug(slug: String): T? = withContext(Dispatchers.IO) {
        dao.getBySlug(slug)
    }

    override fun get(name: Fullname): Flow<T?> {
        return dao.get(name)
    }

    override suspend fun clear() = withContext(Dispatchers.IO) {
        dao.deleteAll()
    }
}
