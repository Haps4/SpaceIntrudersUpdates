package com.example.space

import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

@Serializable
data class AppSettings(
    val language: Language = Language.ENGLISH,
    @Serializable(with = PersistentListSerializer::class)
    val knownLocations: PersistentList<Location> = persistentListOf()
)

@Serializable
data class Location(
    val lat: Double,
    val lng: Double
)

enum class Language {
    ENGLISH, GERMAN, SPANISH
}

object PersistentListSerializer : KSerializer<PersistentList<Location>> {
    private val delegate = ListSerializer(Location.serializer())
    override val descriptor: SerialDescriptor = delegate.descriptor

    override fun serialize(encoder: Encoder, value: PersistentList<Location>) {
        delegate.serialize(encoder, value)
    }

    override fun deserialize(decoder: Decoder): PersistentList<Location> {
        return delegate.deserialize(decoder).toPersistentList()
    }
}