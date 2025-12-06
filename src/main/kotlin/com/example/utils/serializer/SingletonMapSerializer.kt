package com.example.utils.serializer

import kotlinx.serialization.*
import kotlinx.serialization.encoding.*
import kotlinx.serialization.descriptors.*
import org.apache.commons.collections4.map.SingletonMap

// Step 1: 创建 SingletonMapSerializer 实现
@OptIn(ExperimentalSerializationApi::class)
object SingletonMapSerializer : KSerializer<SingletonMap<*, *>> {

    // Step 2: 序列化 - 将 SingletonMap 转换为 JSON
    override val descriptor: SerialDescriptor =
        buildClassSerialDescriptor("SingletonMap") {
            element<String>("key")
            element<String>("value")
        }

    override fun serialize(encoder: Encoder, value: SingletonMap<*, *>) {
        val compositeEncoder = encoder.beginStructure(descriptor)
        // 将 key 和 value 提取并分别编码
        compositeEncoder.encodeStringElement(descriptor, 0, value.keys.first().toString())
        compositeEncoder.encodeStringElement(descriptor, 1, value.values.first().toString())
        compositeEncoder.endStructure(descriptor)
    }

    // Step 3: 反序列化 - 从 JSON 恢复为 SingletonMap
    override fun deserialize(decoder: Decoder): SingletonMap<*, *> {
        val compositeDecoder = decoder.beginStructure(descriptor)
        var key: String? = null
        var value: String? = null

        // 解析 key 和 value
        while (true) {
            when (val index = compositeDecoder.decodeElementIndex(descriptor)) {
                CompositeDecoder.DECODE_DONE -> break
                0 -> key = compositeDecoder.decodeStringElement(descriptor, index)
                1 -> value = compositeDecoder.decodeStringElement(descriptor, index)
                else -> throw SerializationException("Unexpected index $index")
            }
        }
        compositeDecoder.endStructure(descriptor)

        // 创建 SingletonMap
        return SingletonMap(key!!, value!!)
    }
}