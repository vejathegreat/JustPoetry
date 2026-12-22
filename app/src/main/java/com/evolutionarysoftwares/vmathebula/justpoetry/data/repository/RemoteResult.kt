package com.evolutionarysoftwares.vmathebula.justpoetry.data.repository

import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

/**
 * Turns the failures a remote call is expected to have into a [Result]. Anything else,
 * cancellation and programming errors included, keeps propagating.
 */
internal inline fun <T> remoteResult(block: () -> T): Result<T> = try {
    Result.success(block())
} catch (e: IOException) {
    Result.failure(e)
} catch (e: HttpException) {
    Result.failure(e)
} catch (e: SerializationException) {
    Result.failure(e)
}
