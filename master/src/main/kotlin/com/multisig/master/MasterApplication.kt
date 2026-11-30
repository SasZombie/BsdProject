package com.multisig.master

import io.github.cdimascio.dotenv.Dotenv
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class MasterApplication

fun main(args: Array<String>) {

    val dotenv = Dotenv.configure().ignoreIfMissing().load()
    dotenv.entries().forEach{
        System.setProperty(it.key, it.value)
    }
    runApplication<MasterApplication>(*args)
}
