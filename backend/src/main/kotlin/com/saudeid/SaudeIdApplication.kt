package com.saudeid

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

/**
 * Classe principal da aplicação SaúdeID
 * MVP de carteirinha digital de saúde
 */
@SpringBootApplication
class SaudeIdApplication

fun main(args: Array<String>) {
    runApplication<SaudeIdApplication>(*args)
}
