package com.example.data

import com.example.model.OvpnProfile
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

object OvpnParser {

    fun parse(fileName: String, content: String): Result<OvpnProfile> {
        val trimmed = content.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Config file is empty"))
        }

        var remoteHost: String? = null
        var remotePort = 1194
        var protocol = "UDP"
        var cipher = "AES-256-GCM"
        var dev = "TUN"
        var auth = "SHA256"

        trimmed.lineSequence()
            .map { line ->
                // Strip inline comments starting with # or ;
                line.substringBefore("#").substringBefore(";").trim()
            }
            .filter { it.isNotEmpty() }
            .forEach { line ->
                val tokens = line.split(Regex("\\s+"))
                if (tokens.isEmpty()) return@forEach
                when (tokens[0].lowercase(Locale.US)) {
                    "remote" -> {
                        if (tokens.size >= 2 && remoteHost == null) {
                            remoteHost = tokens[1]
                            if (tokens.size >= 3) {
                                tokens[2].toIntOrNull()?.let { remotePort = it }
                            }
                            if (tokens.size >= 4) {
                                val p = tokens[3].uppercase(Locale.US)
                                if (p.contains("TCP")) protocol = "TCP"
                                else if (p.contains("UDP")) protocol = "UDP"
                            }
                        }
                    }
                    "proto" -> {
                        if (tokens.size >= 2) {
                            val p = tokens[1].uppercase(Locale.US)
                            protocol = when {
                                p.startsWith("TCP") -> "TCP"
                                p.startsWith("UDP") -> "UDP"
                                else -> p
                            }
                        }
                    }
                    "data-ciphers" -> {
                        if (tokens.size >= 2) {
                            cipher = tokens[1].split(":").firstOrNull()?.uppercase(Locale.US)
                                ?: cipher
                        }
                    }
                    "cipher" -> {
                        if (tokens.size >= 2) {
                            cipher = tokens[1].uppercase(Locale.US)
                        }
                    }
                    "dev" -> {
                        if (tokens.size >= 2) {
                            dev = tokens[1].uppercase(Locale.US)
                        }
                    }
                    "auth" -> {
                        if (tokens.size >= 2) {
                            auth = tokens[1].uppercase(Locale.US)
                        }
                    }
                }
            }

        val resolvedHost = remoteHost
            ?: return Result.failure(
                IllegalArgumentException("No 'remote <host> <port>' directive found")
            )

        val cleanName = fileName
            .substringAfterLast('/')
            .substringBeforeLast('.')
            .replace('_', ' ')
            .replace('-', ' ')
            .ifBlank { resolvedHost }

        val timeFmt = SimpleDateFormat("HH:mm", Locale.US)

        return Result.success(
            OvpnProfile(
                id = "ovpn-${UUID.randomUUID().toString().take(8)}",
                name = cleanName,
                remoteHost = resolvedHost,
                remotePort = remotePort,
                protocol = protocol,
                cipher = cipher,
                dev = dev,
                auth = auth,
                rawSizeBytes = content.toByteArray(Charsets.UTF_8).size,
                importedAtLabel = timeFmt.format(Date()),
                isBuiltIn = false
            )
        )
    }

    val SAMPLE_OVPN_FILENAME = "zurich-privacy-core.ovpn"

    val SAMPLE_OVPN_CONTENT = """
        # Absolute OS — Sample OpenVPN 2.6 Profile
        client
        dev tun
        proto udp
        remote ch-zrh-04.absolute.vpn 51820
        resolv-retry infinite
        nobind
        persist-key
        persist-tun
        remote-cert-tls server
        data-ciphers AES-256-GCM:CHACHA20-POLY1305
        cipher AES-256-GCM
        auth SHA512
        verb 3
    """.trimIndent()
}
