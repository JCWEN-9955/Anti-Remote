package com.monuk7735.nope.remote.androidtv.protocol

import java.io.ByteArrayOutputStream
import java.io.EOFException
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

/** Length-prefixed (protobuf varint) framing used by both the pairing and the remote channel. */
object VarintFraming {

    /**
     * Upper bound for a single incoming frame. Real messages are well below 64 KiB; the length
     * prefix is attacker-controlled, so it must never be used to size an allocation unchecked.
     */
    const val MAX_FRAME_BYTES = 1 shl 20

    private const val MAX_VARINT_BYTES = 5

    fun writeVarint(value: Int, outputStream: OutputStream) {
        var remaining = value
        while (remaining and 0x7F.inv() != 0) {
            outputStream.write((remaining and 0x7F) or 0x80)
            remaining = remaining ushr 7
        }
        outputStream.write(remaining)
    }

    fun readVarint(inputStream: InputStream): Int {
        var result = 0
        for (index in 0 until MAX_VARINT_BYTES) {
            val byte = inputStream.read()
            if (byte < 0) throw EOFException("End of stream reached while reading varint")
            result = result or ((byte and 0x7F) shl (7 * index))
            if (byte and 0x80 == 0) return result
        }
        throw IllegalArgumentException("Malformed varint: exceeds $MAX_VARINT_BYTES bytes")
    }

    /** Writes header and payload in a single call so they share one TLS record. */
    fun sendFramedMessage(payload: ByteArray, outputStream: OutputStream) {
        val frame = ByteArrayOutputStream(payload.size + MAX_VARINT_BYTES)
        writeVarint(payload.size, frame)
        frame.write(payload)
        synchronized(outputStream) {
            frame.writeTo(outputStream)
            outputStream.flush()
        }
    }

    fun readFramedMessage(
        inputStream: InputStream,
        maxFrameBytes: Int = MAX_FRAME_BYTES,
    ): ByteArray {
        val length = readVarint(inputStream)
        if (length < 0 || length > maxFrameBytes) {
            throw IOException("Refusing frame of $length bytes (limit $maxFrameBytes)")
        }
        val buffer = ByteArray(length)
        var offset = 0
        while (offset < length) {
            val read = inputStream.read(buffer, offset, length - offset)
            if (read < 0) {
                throw EOFException("End of stream before reading full payload of $length bytes")
            }
            offset += read
        }
        return buffer
    }
}
