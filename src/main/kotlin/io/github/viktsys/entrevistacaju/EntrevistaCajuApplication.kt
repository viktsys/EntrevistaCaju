package io.github.viktsys.entrevistacaju

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.cache.annotation.EnableCaching

@SpringBootApplication
@EnableCaching
class EntrevistaCajuApplication

fun main(args: Array<String>) {
    runApplication<EntrevistaCajuApplication>(*args)
}
